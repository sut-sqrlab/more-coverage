package edu.sharif.sqrlab.more_coverage.logic.models

/**
 * Represents a row in a truth table.
 */
data class TruthTableRow(
    val clauseAssignments: ClauseAssignment,
    val predicateValue: Boolean,
    val rowNumber: Int  // 1-based row number
)

/**
 * Represents a complete truth table for a predicate.
 */
data class TruthTable(
    val predicate: Predicate,
    val rows: List<TruthTableRow>
) {
    /**
     * Evaluates the predicate given clause assignments.
     * This is a simplified evaluator - in practice, we'll need to parse and evaluate
     * the actual Python expression at runtime.
     */
    fun evaluate(assignments: ClauseAssignment): Boolean {
        // Find matching row
        val matchingRow = rows.find { row ->
            row.clauseAssignments == assignments
        }
        return matchingRow?.predicateValue ?: false
    }

    /**
     * Gets all rows where the predicate has a specific value.
     */
    fun getRowsWithPredicateValue(value: Boolean): List<TruthTableRow> {
        return rows.filter { it.predicateValue == value }
    }

    /**
     * Gets rows where a specific clause has a specific value.
     */
    fun getRowsWithClauseValue(clauseId: String, value: Boolean): List<TruthTableRow> {
        return rows.filter { it.clauseAssignments[clauseId] == value }
    }
}
