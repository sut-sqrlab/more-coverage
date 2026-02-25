package edu.sharif.sqrlab.more_coverage.logic.analysis

import edu.sharif.sqrlab.more_coverage.logic.models.*

/**
 * Calculates determination conditions for clauses.
 * 
 * For a predicate p and clause c, we compute p_c which represents
 * the conditions under which c determines p.
 * 
 * Method: p_c = p_{c=true} XOR p_{c=false}
 * 
 * If p_c evaluates to true for some assignment of minor clauses,
 * then c determines p under those conditions.
 */
object DeterminationCalculator {

    /**
     * Determines if a clause can determine the predicate.
     * Returns the conditions (as a simplified expression) under which
     * the major clause determines the predicate.
     * 
     * Since we can't do symbolic evaluation easily, we use the truth table approach:
     * Find pairs of rows where only the major clause differs, and check if
     * the predicate values differ.
     */
    fun calculateDeterminationConditions(
        truthTable: TruthTable,
        majorClauseId: String
    ): Set<ClauseAssignment> {
        val conditions = mutableSetOf<ClauseAssignment>()
        val rows = truthTable.rows

        // Group rows by minor clause assignments
        val rowsByMinorClauses = rows.groupBy { row ->
            row.clauseAssignments.filterKeys { it != majorClauseId }
        }

        // For each group of rows with same minor clause values,
        // check if flipping the major clause changes the predicate value
        for ((minorAssignments, groupRows) in rowsByMinorClauses) {
            val rowsWithMajorTrue = groupRows.filter {
                it.clauseAssignments[majorClauseId] == true
            }
            val rowsWithMajorFalse = groupRows.filter {
                it.clauseAssignments[majorClauseId] == false
            }

            // Check if there's a pair where predicate values differ
            for (rowTrue in rowsWithMajorTrue) {
                for (rowFalse in rowsWithMajorFalse) {
                    if (rowTrue.predicateValue != rowFalse.predicateValue) {
                        // This minor clause assignment allows determination
                        conditions.add(minorAssignments)
                        break
                    }
                }
                if (minorAssignments in conditions) break
            }
        }

        return conditions
    }

    /**
     * Checks if a clause determines the predicate for given minor clause assignments.
     */
    fun doesClauseDetermine(
        truthTable: TruthTable,
        majorClauseId: String,
        minorClauseAssignments: ClauseAssignment
    ): Boolean {
        // Find rows matching the minor clause assignments
        val matchingRows = truthTable.rows.filter { row ->
            minorClauseAssignments.all { (clauseId, value) ->
                row.clauseAssignments[clauseId] == value
            }
        }

        val rowsWithMajorTrue = matchingRows.filter {
            it.clauseAssignments[majorClauseId] == true
        }
        val rowsWithMajorFalse = matchingRows.filter {
            it.clauseAssignments[majorClauseId] == false
        }

        // Check if predicate values differ when major clause flips
        for (rowTrue in rowsWithMajorTrue) {
            for (rowFalse in rowsWithMajorFalse) {
                if (rowTrue.predicateValue != rowFalse.predicateValue) {
                    return true
                }
            }
        }

        return false
    }

    /**
     * Finds all pairs of rows where the major clause determines the predicate.
     * Returns pairs of (row with major=true, row with major=false) where predicate differs.
     */
    fun findDeterminingRowPairs(
        truthTable: TruthTable,
        majorClauseId: String
    ): List<Pair<TruthTableRow, TruthTableRow>> {
        val pairs = mutableListOf<Pair<TruthTableRow, TruthTableRow>>()
        val rows = truthTable.rows

        // Group rows by minor clause assignments
        val rowsByMinorClauses = rows.groupBy { row ->
            row.clauseAssignments.filterKeys { it != majorClauseId }
        }

        for ((_, groupRows) in rowsByMinorClauses) {
            val rowsWithMajorTrue = groupRows.filter {
                it.clauseAssignments[majorClauseId] == true
            }
            val rowsWithMajorFalse = groupRows.filter {
                it.clauseAssignments[majorClauseId] == false
            }

            for (rowTrue in rowsWithMajorTrue) {
                for (rowFalse in rowsWithMajorFalse) {
                    if (rowTrue.predicateValue != rowFalse.predicateValue) {
                        pairs.add(Pair(rowTrue, rowFalse))
                    }
                }
            }
        }

        return pairs
    }

    /**
     * Finds rows where the major clause does NOT determine the predicate.
     * Returns sets of rows where minor clauses are the same but predicate doesn't change
     * when major clause flips.
     */
    fun findNonDeterminingRowGroups(
        truthTable: TruthTable,
        majorClauseId: String
    ): List<List<TruthTableRow>> {
        val groups = mutableListOf<List<TruthTableRow>>()
        val rows = truthTable.rows

        // Group rows by minor clause assignments
        val rowsByMinorClauses = rows.groupBy { row ->
            row.clauseAssignments.filterKeys { it != majorClauseId }
        }

        for ((_, groupRows) in rowsByMinorClauses) {
            val rowsWithMajorTrue = groupRows.filter {
                it.clauseAssignments[majorClauseId] == true
            }
            val rowsWithMajorFalse = groupRows.filter {
                it.clauseAssignments[majorClauseId] == false
            }

            // Check if predicate values are the same regardless of major clause
            val predicateValues = groupRows.map { it.predicateValue }.distinct()
            if (predicateValues.size == 1) {
                // All rows have same predicate value - major clause doesn't determine
                groups.add(groupRows)
            }
        }

        return groups
    }
}
