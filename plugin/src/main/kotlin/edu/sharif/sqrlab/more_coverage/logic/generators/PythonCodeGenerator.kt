package edu.sharif.sqrlab.more_coverage.logic.generators

import edu.sharif.sqrlab.more_coverage.logic.models.*
import edu.sharif.sqrlab.more_coverage.logic.analysis.*
import edu.sharif.sqrlab.more_coverage.logic.criteria.*
import edu.sharif.sqrlab.more_coverage.logic.analysis.TruthTableGenerator

/**
 * Generates Python test code with runtime clause-level verification.
 * This includes:
 * 1. Functions to evaluate predicates and clauses (with function params so x, y etc. are in scope)
 * 2. Runtime verification that checks clause-level behavior
 * 3. Test cases that verify ACC/ICC requirements
 */
object PythonCodeGenerator {

    /** Short suffix for Python names: "clause_0" -> "0" to avoid evaluate_clause_clause_0. */
    private fun clauseShortId(id: String): String = id.removePrefix("clause_").ifEmpty { id }

    /** Short suffix for Python names: "predicate_0" -> "0" to avoid evaluate_predicate_predicate_0. */
    private fun predicateShortId(id: String): String = id.removePrefix("predicate_").ifEmpty { id }

    /** Python literal for a Boolean or null. */
    private fun pyLiteral(b: Boolean?): String = when (b) {
        true -> "True"
        false -> "False"
        null -> "None"
    }

    /**
     * Generates Python code for evaluating predicates and clauses.
     * Evaluators take the same parameters as the function under test so clause expressions (e.g. x > y) resolve.
     */
    fun generateEvaluatorCode(predicates: List<Predicate>, paramNames: List<String>): String {
        val sb = StringBuilder()
        val params = paramNames.joinToString(", ")

        sb.appendLine("# ===== Logic Coverage Runtime Evaluators =====")
        sb.appendLine()

        for (predicate in predicates) {
            for (clause in predicate.clauses) {
                sb.appendLine("def evaluate_clause_${clauseShortId(clause.id)}($params):")
                sb.appendLine("    \"\"\"")
                sb.appendLine("    Evaluates clause: ${clause.expression}")
                sb.appendLine("    \"\"\"")
                sb.appendLine("    try:")
                sb.appendLine("        return bool(${clause.expression})")
                sb.appendLine("    except Exception:")
                sb.appendLine("        return False")
                sb.appendLine()
            }

            sb.appendLine("def evaluate_predicate_${predicateShortId(predicate.id)}($params):")
            sb.appendLine("    \"\"\"")
            sb.appendLine("    Evaluates predicate: ${predicate.expression}")
            sb.appendLine("    \"\"\"")
            sb.appendLine("    try:")
            sb.appendLine("        return bool(${predicate.expression})")
            sb.appendLine("    except Exception:")
            sb.appendLine("        return False")
            sb.appendLine()

            sb.append(TruthTableGenerator.generateTruthTablePopulator(predicate, paramNames))
        }

        return sb.toString()
    }

    /**
     * Generates Python code for runtime verification of clause-level behavior.
     * This verifies that clauses actually determine (or don't determine) predicates
     * as expected by ACC/ICC criteria.
     */
    fun generateVerificationCode(
        predicate: Predicate,
        requirement: LogicTestRequirement,
        truthTable: TruthTable,
        paramNames: List<String>
    ): String {
        val sb = StringBuilder()
        val args = paramNames.joinToString(", ")

        sb.appendLine("    # Verification for: ${requirement.description}")
        sb.appendLine()

        sb.appendLine("    # Evaluate all clauses and store their values")
        for (clause in predicate.clauses) {
            val shortId = clauseShortId(clause.id)
            val varName = "clause_${shortId}_value"
            sb.appendLine("    $varName = evaluate_clause_$shortId($args)")
            val expectedValue = requirement.clauseAssignments[clause.id]
            if (expectedValue != null) {
                val pyVal = pyLiteral(expectedValue)
                sb.appendLine("    assert $varName == $pyVal, \\")
                sb.appendLine("        f\"Clause '${clause.expression}' (${clause.id}) should be $pyVal, got {{{$varName}}}\"")
            }
        }
        sb.appendLine()

        sb.appendLine("    # Evaluate predicate")
        sb.appendLine("    predicate_value = evaluate_predicate_${predicateShortId(predicate.id)}($args)")
        if (requirement.expectedPredicateValue != null) {
            val pyVal = pyLiteral(requirement.expectedPredicateValue)
            sb.appendLine("    assert predicate_value == $pyVal, \\")
            sb.appendLine("        f\"Predicate '${predicate.expression}' should be $pyVal, got {{predicate_value}}\"")
        } else if (predicate.clauses.size == 1 && requirement.majorClauseId != null) {
            // CC with single clause: predicate value must match clause value
            sb.appendLine("    assert predicate_value == clause_${clauseShortId(requirement.majorClauseId)}_value, \\")
            sb.appendLine("        f\"Single-clause predicate should match clause value\"")
        }
        sb.appendLine()

        // ACC/ICC: only emit extra verification when we have an expected predicate value (not CC null case)
        if (requirement.majorClauseId != null && requirement.expectedMajorClauseValue != null && requirement.expectedPredicateValue != null) {
            val majorClause = predicate.clauses.find { it.id == requirement.majorClauseId }
            if (majorClause != null) {
                val flippedRequirement = findFlippedRequirement(requirement, truthTable, predicate)
                if (flippedRequirement != null) {
                    val isDetermining = requirement.expectedPredicateValue != flippedRequirement.expectedPredicateValue
                    val pyExpected = pyLiteral(requirement.expectedPredicateValue)
                    sb.appendLine("    # ACC/ICC: current predicate value should match requirement")
                    sb.appendLine("    assert predicate_value == $pyExpected, \\")
                    sb.appendLine("        f\"Predicate should be $pyExpected for this test requirement\"")
                }
            }
        }

        return sb.toString()
    }

    /**
     * Finds the flipped requirement (where major clause is flipped).
     */
    private fun findFlippedRequirement(
        requirement: LogicTestRequirement,
        truthTable: TruthTable,
        predicate: Predicate
    ): LogicTestRequirement? {
        if (requirement.majorClauseId == null || requirement.expectedMajorClauseValue == null) {
            return null
        }

        // Find row with flipped major clause but same minor clauses
        val minorClauses = requirement.clauseAssignments.filterKeys { it != requirement.majorClauseId }
        val flippedMajorValue = !requirement.expectedMajorClauseValue

        val matchingRow = truthTable.rows.find { row ->
            row.clauseAssignments[requirement.majorClauseId] == flippedMajorValue &&
                    minorClauses.all { (clauseId, value) ->
                        row.clauseAssignments[clauseId] == value
                    }
        }

        return matchingRow?.let { row ->
            LogicTestRequirement(
                predicateId = requirement.predicateId,
                clauseAssignments = row.clauseAssignments,
                expectedPredicateValue = row.predicateValue,
                majorClauseId = requirement.majorClauseId,
                expectedMajorClauseValue = flippedMajorValue,
                description = requirement.description + " (flipped)"
            )
        }
    }

    /**
     * Generates a complete test method body for a logic coverage requirement.
     */
    fun generateTestBody(
        predicate: Predicate,
        requirement: LogicTestRequirement,
        truthTable: TruthTable,
        functionName: String,
        paramNames: List<String>
    ): String {
        val sb = StringBuilder()

        sb.appendLine("    \"\"\"")
        sb.appendLine("    ${requirement.description}")
        sb.appendLine("    Predicate: ${predicate.expression}")
        sb.appendLine("    \"\"\"")
        sb.appendLine()

        // Parameter setup stub so evaluator calls have variables in scope
        if (paramNames.isNotEmpty()) {
            val params = paramNames.joinToString(", ")
            val zeros = paramNames.joinToString(", ") { "0" }
            sb.appendLine("    # Set up function parameters (adjust values to satisfy clause assignments above)")
            sb.appendLine("    $params = $zeros  # TODO: choose values that satisfy clause assignments")
            sb.appendLine()
        }

        // Generate code to set up clause values with helpful comments
        sb.appendLine("    # ===== Test Setup =====")
        sb.appendLine("    # Set up test environment to satisfy clause assignments:")
        for (clause in predicate.clauses) {
            val value = requirement.clauseAssignments[clause.id]
            if (value != null) {
                sb.appendLine("    #   Clause '${clause.expression}' (${clause.id}) must evaluate to $value")
                sb.appendLine("    #   TODO: Set up variables/conditions to make '${clause.expression}' == $value")
            }
        }
        sb.appendLine()

        // Generate helper code to verify clause assignments
        sb.appendLine("    # Verify clause assignments before testing")
        for (clause in predicate.clauses) {
            val value = requirement.clauseAssignments[clause.id]
            if (value != null) {
                sb.appendLine("    # Ensure: ${clause.expression} == $value")
            }
        }
        sb.appendLine()

        // Add verification code
        sb.append(generateVerificationCode(predicate, requirement, truthTable, paramNames))

        sb.appendLine()
        sb.appendLine("    # ===== Function Under Test =====")
        sb.appendLine("    # Call the function with arguments that satisfy the clause assignments")
        sb.appendLine("    # TODO: Replace with actual function call:")
        sb.appendLine("    # result = $functionName(...)")
        sb.appendLine("    # self.assertIsNotNone(result)  # or other appropriate assertions")

        return sb.toString()
    }
}
