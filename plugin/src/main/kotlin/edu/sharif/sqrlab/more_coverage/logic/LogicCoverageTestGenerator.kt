package edu.sharif.sqrlab.more_coverage.logic

import com.jetbrains.python.psi.impl.PyFunctionImpl
import edu.sharif.sqrlab.more_coverage.logic.models.*
import edu.sharif.sqrlab.more_coverage.logic.extractors.PredicateExtractor
import edu.sharif.sqrlab.more_coverage.logic.analysis.*
import edu.sharif.sqrlab.more_coverage.logic.criteria.*
import edu.sharif.sqrlab.more_coverage.logic.generators.PythonCodeGenerator
import edu.sharif.sqrlab.more_coverage.models.TestCase

/**
 * Main generator for logic coverage test cases.
 * This class orchestrates predicate extraction, truth table generation,
 * requirement generation, and Python code generation.
 */
class LogicCoverageTestGenerator(
    private val criterion: LogicCoverageCriterion
) {

    /**
     * Generates test cases for a function based on the selected criterion.
     */
    fun generate(function: PyFunctionImpl): Iterable<TestCase> {
        val testCases = mutableListOf<TestCase>()

        // Step 1: Extract predicates from the function
        val predicates = PredicateExtractor.extractPredicates(function)
        // Extract parameter names used for evaluator functions (function params + extra free vars like loop indices)
        val evaluatorParamNames = computeEvaluatorParamNames(function, predicates)

        if (predicates.isEmpty()) {
            // No predicates found - return a single test case explaining this
            testCases.add(
                TestCase(
                    name = "${function.name ?: "func"}_no_predicates",
                    description = "# No predicates found in function ${function.name}",
                    expectedLines = emptySet(),
                    body = "pass  # No predicates to test"
                )
            )
            return testCases
        }

        // Step 2: Generate truth tables and requirements for each predicate
        for (predicate in predicates) {
            val truthTable = TruthTableGenerator.generateTruthTable(predicate)

            // Step 3: Generate test requirements based on criterion
            val generator = getGenerator(criterion)
            val requirements = generator.generateRequirements(predicate, truthTable)

            val predicateShortId = predicate.id.removePrefix("predicate_").ifEmpty { predicate.id }
            if (requirements.isEmpty()) {
                // Criterion has no requirements for this predicate (e.g. GICC/RICC for single-clause)
                testCases.add(
                    TestCase(
                        name = "${function.name ?: "func"}_${criterion.name.lowercase()}_${predicateShortId}_no_requirements",
                        description = "# ${criterion.name}: No test requirements for this predicate.",
                        expectedLines = emptySet(),
                        body = "pass  # No requirements for this criterion for this predicate"
                    )
                )
                continue
            }

            // Step 4: Convert requirements to test cases
            for ((index, requirement) in requirements.withIndex()) {
                val testBody = PythonCodeGenerator.generateTestBody(
                    predicate = predicate,
                    requirement = requirement,
                    truthTable = truthTable,
                    functionName = function.name ?: "func",
                    paramNames = evaluatorParamNames
                )

                val description = buildDescription(predicate, requirement, index)
                val expectedLines = listOfNotNull(predicate.lineNumber).toSet()

                testCases.add(
                    TestCase(
                        name = "${function.name ?: "func"}_${criterion.name.lowercase()}_${predicateShortId}_$index",
                        description = description,
                        expectedLines = expectedLines,
                        body = testBody
                    )
                )
            }
        }

        return testCases
    }

    private fun getGenerator(criterion: LogicCoverageCriterion): CoverageCriterionGenerator {
        return when (criterion) {
            LogicCoverageCriterion.PC -> PredicateCoverageGenerator
            LogicCoverageCriterion.CC -> ClauseCoverageGenerator
            LogicCoverageCriterion.CoC -> CombinatorialCoverageGenerator
            LogicCoverageCriterion.GACC -> GeneralActiveClauseCoverageGenerator
            LogicCoverageCriterion.CACC -> CorrelatedActiveClauseCoverageGenerator
            LogicCoverageCriterion.RACC -> RestrictedActiveClauseCoverageGenerator
            LogicCoverageCriterion.GICC -> GeneralInactiveClauseCoverageGenerator
            LogicCoverageCriterion.RICC -> RestrictedInactiveClauseCoverageGenerator
        }
    }

    private fun buildDescription(
        predicate: Predicate,
        requirement: LogicTestRequirement,
        index: Int
    ): String {
        val sb = StringBuilder()
        sb.appendLine("# ${requirement.description}")
        sb.appendLine("# Predicate: ${predicate.expression}")
        sb.appendLine("# Criterion: ${criterion.name}")
        sb.appendLine("# Clause assignments:")
        requirement.clauseAssignments.forEach { (clauseId, value) ->
            val clause = predicate.clauses.find { it.id == clauseId }
            sb.appendLine("#   ${clause?.expression ?: clauseId} = $value")
        }
        if (requirement.expectedPredicateValue != null) {
            sb.appendLine("# Expected predicate value: ${requirement.expectedPredicateValue}")
        }
        return sb.toString()
    }

    /**
     * Generates the Python code preamble (evaluators, truth table population, etc.)
     */
    fun generatePreamble(function: PyFunctionImpl, predicates: List<Predicate>): String {
        val sb = StringBuilder()
        val evaluatorParamNames = computeEvaluatorParamNames(function, predicates)

        // Generate evaluator functions (using extended param list so local vars like loop indices are in scope)
        sb.append(PythonCodeGenerator.generateEvaluatorCode(predicates, evaluatorParamNames))

        // Generate truth table population code
        sb.appendLine("# ===== Truth Table Population =====")
        sb.appendLine("# Truth tables will be populated at runtime")
        sb.appendLine()

        return sb.toString()
    }

    /**
     * Computes the parameter list used by evaluator functions and test bodies.
     * Starts from the function's formal parameters (excluding 'self') and adds
     * any extra free variable names that appear in predicate/clause expressions
     * (e.g., loop indices like 'i' in 'i < n').
     */
    private fun computeEvaluatorParamNames(
        function: PyFunctionImpl,
        predicates: List<Predicate>
    ): List<String> {
        // Base parameters: actual function parameters (excluding 'self')
        val baseParams = function.parameterList?.parameters
            ?.mapNotNull { it.name }
            ?.filter { it != "self" }
            ?: emptyList()

        if (predicates.isEmpty()) return baseParams

        val baseSet = baseParams.toSet()
        val extras = linkedSetOf<String>()

        // Very lightweight identifier extraction from expression strings.
        // This is heuristic but sufficient for simple teaching examples.
        val identifierRegex = Regex("[A-Za-z_][A-Za-z0-9_]*")
        val pythonKeywords = setOf(
            "and", "or", "not",
            "if", "else", "elif", "for", "while",
            "in", "is", "return", "def", "class",
            "lambda", "try", "except", "finally", "with", "as",
            "pass", "break", "continue", "from", "import",
            "global", "nonlocal", "raise", "yield", "assert", "del",
            "True", "False", "None"
        )

        fun collectFromExpression(expr: String) {
            for (match in identifierRegex.findAll(expr)) {
                val name = match.value
                if (name in baseSet) continue
                if (name in pythonKeywords) continue
                extras.add(name)
            }
        }

        for (predicate in predicates) {
            collectFromExpression(predicate.expression)
            predicate.clauses.forEach { clause ->
                collectFromExpression(clause.expression)
            }
        }

        // Deterministic order: base params first, then extras alphabetically.
        return if (extras.isEmpty()) baseParams else baseParams + extras.toList().sorted()
    }
}
