package edu.sharif.sqrlab.more_coverage.logic.criteria

import edu.sharif.sqrlab.more_coverage.logic.models.*
import edu.sharif.sqrlab.more_coverage.logic.analysis.*

/**
 * Enumeration of all semantic logic coverage criteria.
 */
enum class LogicCoverageCriterion {
    PC,   // Predicate Coverage
    CC,   // Clause Coverage
    CoC,  // Combinatorial Coverage
    GACC, // General Active Clause Coverage
    CACC, // Correlated Active Clause Coverage
    RACC, // Restricted Active Clause Coverage
    GICC, // General Inactive Clause Coverage
    RICC  // Restricted Inactive Clause Coverage
}

/**
 * Base interface for coverage criterion generators.
 */
interface CoverageCriterionGenerator {
    val criterion: LogicCoverageCriterion

    /**
     * Generates test requirements for a predicate.
     */
    fun generateRequirements(
        predicate: Predicate,
        truthTable: TruthTable
    ): List<LogicTestRequirement>
}

/**
 * Predicate Coverage (PC): For each predicate p, TR contains
 * two requirements: p evaluates to true, and p evaluates to false.
 */
object PredicateCoverageGenerator : CoverageCriterionGenerator {
    override val criterion = LogicCoverageCriterion.PC

    override fun generateRequirements(
        predicate: Predicate,
        truthTable: TruthTable
    ): List<LogicTestRequirement> {
        val trueRows = truthTable.getRowsWithPredicateValue(true)
        val falseRows = truthTable.getRowsWithPredicateValue(false)

        val requirements = mutableListOf<LogicTestRequirement>()

        if (trueRows.isNotEmpty()) {
            requirements.add(
                LogicTestRequirement(
                    predicateId = predicate.id,
                    clauseAssignments = trueRows.first().clauseAssignments,
                    expectedPredicateValue = true,
                    description = "Predicate ${predicate.id} evaluates to TRUE"
                )
            )
        }

        if (falseRows.isNotEmpty()) {
            requirements.add(
                LogicTestRequirement(
                    predicateId = predicate.id,
                    clauseAssignments = falseRows.first().clauseAssignments,
                    expectedPredicateValue = false,
                    description = "Predicate ${predicate.id} evaluates to FALSE"
                )
            )
        }

        return requirements
    }
}

/**
 * Clause Coverage (CC): For each clause c, TR contains
 * two requirements: c evaluates to true, and c evaluates to false.
 */
object ClauseCoverageGenerator : CoverageCriterionGenerator {
    override val criterion = LogicCoverageCriterion.CC

    override fun generateRequirements(
        predicate: Predicate,
        truthTable: TruthTable
    ): List<LogicTestRequirement> {
        val requirements = mutableListOf<LogicTestRequirement>()

        for (clause in predicate.clauses) {
            val trueRows = truthTable.getRowsWithClauseValue(clause.id, true)
            val falseRows = truthTable.getRowsWithClauseValue(clause.id, false)

            if (trueRows.isNotEmpty()) {
                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = trueRows.first().clauseAssignments,
                        expectedPredicateValue = null,
                        majorClauseId = clause.id,
                        expectedMajorClauseValue = true,
                        description = "Clause ${clause.id} (${clause.expression}) evaluates to TRUE"
                    )
                )
            }

            if (falseRows.isNotEmpty()) {
                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = falseRows.first().clauseAssignments,
                        expectedPredicateValue = null,
                        majorClauseId = clause.id,
                        expectedMajorClauseValue = false,
                        description = "Clause ${clause.id} (${clause.expression}) evaluates to FALSE"
                    )
                )
            }
        }

        return requirements
    }
}

/**
 * Combinatorial Coverage (CoC): For each predicate p, TR has test requirements
 * for the clauses in Cp to evaluate to each possible combination of truth values.
 */
object CombinatorialCoverageGenerator : CoverageCriterionGenerator {
    override val criterion = LogicCoverageCriterion.CoC

    override fun generateRequirements(
        predicate: Predicate,
        truthTable: TruthTable
    ): List<LogicTestRequirement> {
        return truthTable.rows.map { row ->
            LogicTestRequirement(
                predicateId = predicate.id,
                clauseAssignments = row.clauseAssignments,
                // For pure CoC we only require each clause combination to occur;
                // we do not constrain the predicate's expected value here.
                expectedPredicateValue = null,
                description = "Combinatorial coverage: row ${row.rowNumber} of truth table"
            )
        }
    }
}

/**
 * General Active Clause Coverage (GACC): For each predicate p and each major clause ci,
 * choose minor clauses cj so that ci determines p. TR has two requirements for each ci:
 * ci evaluates to true and ci evaluates to false. The values chosen for the minor clauses
 * do not need to be the same when ci is true as when ci is false.
 */
object GeneralActiveClauseCoverageGenerator : CoverageCriterionGenerator {
    override val criterion = LogicCoverageCriterion.GACC

    override fun generateRequirements(
        predicate: Predicate,
        truthTable: TruthTable
    ): List<LogicTestRequirement> {
        val requirements = mutableListOf<LogicTestRequirement>()

        for (majorClause in predicate.clauses) {
            val determiningPairs = DeterminationCalculator.findDeterminingRowPairs(
                truthTable,
                majorClause.id
            )

            if (determiningPairs.isNotEmpty()) {
                // Use the first pair found
                val (rowTrue, rowFalse) = determiningPairs.first()

                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = rowTrue.clauseAssignments,
                        expectedPredicateValue = rowTrue.predicateValue,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = true,
                        description = "GACC: ${majorClause.id} = TRUE determines predicate"
                    )
                )

                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = rowFalse.clauseAssignments,
                        expectedPredicateValue = rowFalse.predicateValue,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = false,
                        description = "GACC: ${majorClause.id} = FALSE determines predicate"
                    )
                )
            }
        }

        return requirements
    }
}

/**
 * Correlated Active Clause Coverage (CACC): Like GACC, but requires that
 * the values chosen for the minor clauses must cause p to be true for one value
 * of the major clause ci and false for the other.
 */
object CorrelatedActiveClauseCoverageGenerator : CoverageCriterionGenerator {
    override val criterion = LogicCoverageCriterion.CACC

    override fun generateRequirements(
        predicate: Predicate,
        truthTable: TruthTable
    ): List<LogicTestRequirement> {
        val requirements = mutableListOf<LogicTestRequirement>()

        for (majorClause in predicate.clauses) {
            val determiningPairs = DeterminationCalculator.findDeterminingRowPairs(
                truthTable,
                majorClause.id
            )

            // Filter pairs where predicate values differ
            val validPairs = determiningPairs.filter { (rowTrue, rowFalse) ->
                rowTrue.predicateValue != rowFalse.predicateValue
            }

            if (validPairs.isNotEmpty()) {
                val (rowTrue, rowFalse) = validPairs.first()

                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = rowTrue.clauseAssignments,
                        expectedPredicateValue = rowTrue.predicateValue,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = true,
                        description = "CACC: ${majorClause.id} = TRUE determines predicate (p=${rowTrue.predicateValue})"
                    )
                )

                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = rowFalse.clauseAssignments,
                        expectedPredicateValue = rowFalse.predicateValue,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = false,
                        description = "CACC: ${majorClause.id} = FALSE determines predicate (p=${rowFalse.predicateValue})"
                    )
                )
            }
        }

        return requirements
    }
}

/**
 * Restricted Active Clause Coverage (RACC): Like CACC, but requires that
 * the values chosen for the minor clauses cj must be the same when ci is true
 * as when ci is false.
 */
object RestrictedActiveClauseCoverageGenerator : CoverageCriterionGenerator {
    override val criterion = LogicCoverageCriterion.RACC

    override fun generateRequirements(
        predicate: Predicate,
        truthTable: TruthTable
    ): List<LogicTestRequirement> {
        val requirements = mutableListOf<LogicTestRequirement>()

        for (majorClause in predicate.clauses) {
            val determiningPairs = DeterminationCalculator.findDeterminingRowPairs(
                truthTable,
                majorClause.id
            )

            // Find pairs where minor clauses are identical
            val validPairs = determiningPairs.filter { (rowTrue, rowFalse) ->
                val minorClausesTrue = rowTrue.clauseAssignments.filterKeys { it != majorClause.id }
                val minorClausesFalse = rowFalse.clauseAssignments.filterKeys { it != majorClause.id }
                minorClausesTrue == minorClausesFalse &&
                        rowTrue.predicateValue != rowFalse.predicateValue
            }

            if (validPairs.isNotEmpty()) {
                val (rowTrue, rowFalse) = validPairs.first()

                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = rowTrue.clauseAssignments,
                        expectedPredicateValue = rowTrue.predicateValue,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = true,
                        description = "RACC: ${majorClause.id} = TRUE determines predicate (p=${rowTrue.predicateValue})"
                    )
                )

                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = rowFalse.clauseAssignments,
                        expectedPredicateValue = rowFalse.predicateValue,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = false,
                        description = "RACC: ${majorClause.id} = FALSE determines predicate (p=${rowFalse.predicateValue})"
                    )
                )
            }
        }

        return requirements
    }
}

/**
 * General Inactive Clause Coverage (GICC): For each predicate p and each major clause ci,
 * choose minor clauses cj so that ci does NOT determine p. TR has four requirements:
 * (1) ci = true with p = true, (2) ci = false with p = true,
 * (3) ci = true with p = false, (4) ci = false with p = false.
 * The values chosen for the minor clauses cj may vary among the four cases.
 */
object GeneralInactiveClauseCoverageGenerator : CoverageCriterionGenerator {
    override val criterion = LogicCoverageCriterion.GICC

    override fun generateRequirements(
        predicate: Predicate,
        truthTable: TruthTable
    ): List<LogicTestRequirement> {
        val requirements = mutableListOf<LogicTestRequirement>()

        for (majorClause in predicate.clauses) {
            val nonDeterminingGroups = DeterminationCalculator.findNonDeterminingRowGroups(
                truthTable,
                majorClause.id
            )
            if (nonDeterminingGroups.isEmpty()) continue

            // Try to realize up to four textbook cases across ALL non-determining groups:
            // (ci=true,p=true), (ci=false,p=true), (ci=true,p=false), (ci=false,p=false).
            var case1: TruthTableRow? = null // ci = true,  p = true
            var case2: TruthTableRow? = null // ci = false, p = true
            var case3: TruthTableRow? = null // ci = true,  p = false
            var case4: TruthTableRow? = null // ci = false, p = false

            for (group in nonDeterminingGroups) {
                if (case1 == null) {
                    case1 = group.find {
                        it.clauseAssignments[majorClause.id] == true && it.predicateValue == true
                    }
                }
                if (case2 == null) {
                    case2 = group.find {
                        it.clauseAssignments[majorClause.id] == false && it.predicateValue == true
                    }
                }
                if (case3 == null) {
                    case3 = group.find {
                        it.clauseAssignments[majorClause.id] == true && it.predicateValue == false
                    }
                }
                if (case4 == null) {
                    case4 = group.find {
                        it.clauseAssignments[majorClause.id] == false && it.predicateValue == false
                    }
                }
                if (case1 != null && case2 != null && case3 != null && case4 != null) {
                    break
                }
            }

            case1?.let {
                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = it.clauseAssignments,
                        expectedPredicateValue = true,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = true,
                        description = "GICC: ${majorClause.id} = TRUE, p = TRUE (inactive)"
                    )
                )
            }

            case2?.let {
                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = it.clauseAssignments,
                        expectedPredicateValue = true,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = false,
                        description = "GICC: ${majorClause.id} = FALSE, p = TRUE (inactive)"
                    )
                )
            }

            case3?.let {
                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = it.clauseAssignments,
                        expectedPredicateValue = false,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = true,
                        description = "GICC: ${majorClause.id} = TRUE, p = FALSE (inactive)"
                    )
                )
            }

            case4?.let {
                requirements.add(
                    LogicTestRequirement(
                        predicateId = predicate.id,
                        clauseAssignments = it.clauseAssignments,
                        expectedPredicateValue = false,
                        majorClauseId = majorClause.id,
                        expectedMajorClauseValue = false,
                        description = "GICC: ${majorClause.id} = FALSE, p = FALSE (inactive)"
                    )
                )
            }
        }

        return requirements
    }
}

/**
 * Restricted Inactive Clause Coverage (RICC): Like GICC, but requires that
 * the values chosen for the minor clauses cj must be the same in cases (1) and (2),
 * and also the same in cases (3) and (4).
 */
object RestrictedInactiveClauseCoverageGenerator : CoverageCriterionGenerator {
    override val criterion = LogicCoverageCriterion.RICC

    override fun generateRequirements(
        predicate: Predicate,
        truthTable: TruthTable
    ): List<LogicTestRequirement> {
        val requirements = mutableListOf<LogicTestRequirement>()

        for (majorClause in predicate.clauses) {
            val nonDeterminingGroups = DeterminationCalculator.findNonDeterminingRowGroups(
                truthTable,
                majorClause.id
            )
            if (nonDeterminingGroups.isEmpty()) continue

            // For RICC we want, per clause:
            // - one inactive pair with p = true (ci=true/false, same minors)
            // - one inactive pair with p = false (ci=true/false, same minors)
            var trueGroup: List<TruthTableRow>? = null
            var falseGroup: List<TruthTableRow>? = null

            for (group in nonDeterminingGroups) {
                val pVal = group.firstOrNull()?.predicateValue ?: continue
                val hasTrue = group.any { it.clauseAssignments[majorClause.id] == true }
                val hasFalse = group.any { it.clauseAssignments[majorClause.id] == false }
                if (!hasTrue || !hasFalse) continue

                if (pVal && trueGroup == null) {
                    trueGroup = group
                } else if (!pVal && falseGroup == null) {
                    falseGroup = group
                }

                if (trueGroup != null && falseGroup != null) break
            }

            // Cases 1 and 2: same minor clauses, p = true
            trueGroup?.let { group ->
                val case1 = group.find {
                    it.clauseAssignments[majorClause.id] == true && it.predicateValue == true
                }
                val case2 = group.find {
                    it.clauseAssignments[majorClause.id] == false && it.predicateValue == true
                }
                if (case1 != null && case2 != null) {
                    requirements.add(
                        LogicTestRequirement(
                            predicateId = predicate.id,
                            clauseAssignments = case1.clauseAssignments,
                            expectedPredicateValue = true,
                            majorClauseId = majorClause.id,
                            expectedMajorClauseValue = true,
                            description = "RICC: ${majorClause.id} = TRUE, p = TRUE (inactive)"
                        )
                    )
                    requirements.add(
                        LogicTestRequirement(
                            predicateId = predicate.id,
                            clauseAssignments = case2.clauseAssignments,
                            expectedPredicateValue = true,
                            majorClauseId = majorClause.id,
                            expectedMajorClauseValue = false,
                            description = "RICC: ${majorClause.id} = FALSE, p = TRUE (inactive)"
                        )
                    )
                }
            }

            // Cases 3 and 4: same minor clauses, p = false
            falseGroup?.let { group ->
                val case3 = group.find {
                    it.clauseAssignments[majorClause.id] == true && it.predicateValue == false
                }
                val case4 = group.find {
                    it.clauseAssignments[majorClause.id] == false && it.predicateValue == false
                }
                if (case3 != null && case4 != null) {
                    requirements.add(
                        LogicTestRequirement(
                            predicateId = predicate.id,
                            clauseAssignments = case3.clauseAssignments,
                            expectedPredicateValue = false,
                            majorClauseId = majorClause.id,
                            expectedMajorClauseValue = true,
                            description = "RICC: ${majorClause.id} = TRUE, p = FALSE (inactive)"
                        )
                    )
                    requirements.add(
                        LogicTestRequirement(
                            predicateId = predicate.id,
                            clauseAssignments = case4.clauseAssignments,
                            expectedPredicateValue = false,
                            majorClauseId = majorClause.id,
                            expectedMajorClauseValue = false,
                            description = "RICC: ${majorClause.id} = FALSE, p = FALSE (inactive)"
                        )
                    )
                }
            }
        }

        return requirements
    }
}
