package edu.sharif.sqrlab.more_coverage.coverages.logic

import com.jetbrains.python.psi.impl.PyFunctionImpl
import edu.sharif.sqrlab.more_coverage.AbstractCoverageTestGeneratorAction
import edu.sharif.sqrlab.more_coverage.LogicCoverageAction
import edu.sharif.sqrlab.more_coverage.logic.LogicCoverageTestGenerator
import edu.sharif.sqrlab.more_coverage.logic.criteria.LogicCoverageCriterion
import edu.sharif.sqrlab.more_coverage.logic.extractors.PredicateExtractor
import edu.sharif.sqrlab.more_coverage.models.TestCase

class CorrelatedActiveClauseCoverage : AbstractCoverageTestGeneratorAction(), LogicCoverageAction {
    override val name: String = "Correlated Active Clause Coverage (CACC)"

    private val generator = LogicCoverageTestGenerator(LogicCoverageCriterion.CACC)

    override fun generate(function: PyFunctionImpl): Iterable<TestCase> {
        return generator.generate(function)
    }

    override fun generateLogicCoveragePreamble(function: PyFunctionImpl): String {
        val predicates = PredicateExtractor.extractPredicates(function)
        return generator.generatePreamble(function, predicates)
    }
}
