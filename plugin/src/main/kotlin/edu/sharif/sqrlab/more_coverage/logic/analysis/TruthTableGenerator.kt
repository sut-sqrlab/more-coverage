package edu.sharif.sqrlab.more_coverage.logic.analysis

import edu.sharif.sqrlab.more_coverage.logic.models.*

/**
 * Generates truth tables for predicates.
 * Since we can't actually evaluate Python expressions at compile time,
 * we generate the structure and rely on runtime evaluation.
 */
object TruthTableGenerator {

    private fun clauseShortId(id: String): String = id.removePrefix("clause_").ifEmpty { id }
    private fun predicateShortId(id: String): String = id.removePrefix("predicate_").ifEmpty { id }

    /**
     * Simple boolean AST over predicate clauses.
     * We keep this local and minimal: only AND / OR with Python-like precedence (AND binds tighter than OR).
     */
    private sealed interface BoolNode {
        data class Var(val index: Int) : BoolNode
        data class And(val left: BoolNode, val right: BoolNode) : BoolNode
        data class Or(val left: BoolNode, val right: BoolNode) : BoolNode
    }

    /**
     * Normalizes a subexpression for matching: trim and remove outer parentheses if they wrap the whole string.
     */
    private fun normalizeSegment(s: String): String {
        var t = s.trim()
        while (t.startsWith("(") && t.endsWith(")")) {
            var depth = 0
            var matching = true
            for (i in t.indices) {
                when (t[i]) {
                    '(' -> depth++
                    ')' -> {
                        depth--; if (depth == 0 && i < t.lastIndex) {
                            matching = false; break
                        }
                    }
                }
            }
            if (matching && depth == 0) t = t.drop(1).dropLast(1).trim() else break
        }
        return t
    }

    /**
     * Splits [expr] by [delim] only at top level (ignoring delimiters inside parentheses).
     */
    private fun splitTopLevel(expr: String, delim: String): List<String> {
        val parts = mutableListOf<String>()
        var start = 0
        var depth = 0
        var i = 0
        while (i <= expr.length - delim.length) {
            when {
                expr[i] == '(' -> {
                    depth++; i++
                }

                expr[i] == ')' -> {
                    depth--; i++
                }

                depth == 0 && expr.regionMatches(i, delim, 0, delim.length) -> {
                    parts.add(expr.substring(start, i))
                    i += delim.length
                    start = i
                }

                else -> i++
            }
        }
        parts.add(expr.substring(start))
        return parts.map { it.trim() }.filter { it.isNotEmpty() }
    }

    /**
     * Parses predicate.expression into a structure: list of OR-terms, each OR-term is a list of clause indices (AND together).
     * Matches Python precedence: AND binds tighter than OR, so "a or b and c" => a or (b and c).
     */
    private fun parsePredicateStructure(predicate: Predicate): List<List<Int>>? {
        val expr = predicate.expression
        val normalizedExpr = normalizeSegment(expr)
        val clauses = predicate.clauses
        if (clauses.isEmpty()) return null
        if (clauses.size == 1) return listOf(listOf(0))

        // Build a BoolNode AST first, then convert to DNF-like OR-of-ANDs over the clause indices.
        val root = parsePredicateAstInternal(normalizedExpr, clauses) ?: return null
        val terms = mutableListOf<MutableList<Int>>()

        fun collect(node: BoolNode, currentConjunction: MutableSet<Int>) {
            when (node) {
                is BoolNode.Var -> currentConjunction.add(node.index)
                is BoolNode.And -> {
                    collect(node.left, currentConjunction)
                    collect(node.right, currentConjunction)
                }

                is BoolNode.Or -> {
                    // For OR we need to branch the current conjunction.
                    val leftSet = currentConjunction.toMutableSet()
                    val rightSet = currentConjunction.toMutableSet()
                    collect(node.left, leftSet)
                    collect(node.right, rightSet)
                    if (leftSet.isNotEmpty()) terms.add(leftSet.toMutableList())
                    if (rightSet.isNotEmpty()) terms.add(rightSet.toMutableList())
                }
            }
        }

        // Start with an empty conjunction and expand.
        when (root) {
            is BoolNode.Or -> collect(root, mutableSetOf())
            is BoolNode.And, is BoolNode.Var -> {
                val base = mutableSetOf<Int>()
                collect(root, base)
                if (base.isNotEmpty()) terms.add(base.toMutableList())
            }
        }

        return if (terms.isEmpty()) null else terms
    }

    /**
     * Parses the predicate expression into a BoolNode AST, respecting Python precedence:
     * AND binds tighter than OR, and parentheses can override precedence.
     *
     * We only treat predicates as compositions of the already-extracted clauses; any leaf
     * that cannot be mapped back to a clause causes parsing to fail (and the old heuristic is used).
     */
    private fun parsePredicateAstInternal(expr: String, clauses: List<Clause>): BoolNode? {
        val s = normalizeSegment(expr)
        if (s.isEmpty()) return null

        // First, split on top-level " or " (lowest precedence).
        var depth = 0
        var i = 0
        while (i <= s.length - 4) {
            when (s[i]) {
                '(' -> {
                    depth++
                    i++
                }

                ')' -> {
                    depth--
                    i++
                }

                else -> {
                    if (depth == 0 && s.regionMatches(i, " or ", 0, 4)) {
                        val leftPart = s.substring(0, i)
                        val rightPart = s.substring(i + 4)
                        val leftNode = parsePredicateAstInternal(leftPart, clauses) ?: return null
                        val rightNode = parsePredicateAstInternal(rightPart, clauses) ?: return null
                        return BoolNode.Or(leftNode, rightNode)
                    }
                    i++
                }
            }
        }

        // Then, split on top-level " and ".
        depth = 0
        i = 0
        while (i <= s.length - 5) {
            when (s[i]) {
                '(' -> {
                    depth++
                    i++
                }

                ')' -> {
                    depth--
                    i++
                }

                else -> {
                    if (depth == 0 && s.regionMatches(i, " and ", 0, 5)) {
                        val leftPart = s.substring(0, i)
                        val rightPart = s.substring(i + 5)
                        val leftNode = parsePredicateAstInternal(leftPart, clauses) ?: return null
                        val rightNode = parsePredicateAstInternal(rightPart, clauses) ?: return null
                        return BoolNode.And(leftNode, rightNode)
                    }
                    i++
                }
            }
        }

        // Leaf: must match exactly one clause expression (up to surrounding parentheses/whitespace).
        val normalizedLeaf = normalizeSegment(s)
        val index = clauses.indexOfFirst { normalizeSegment(it.expression.trim()) == normalizedLeaf }
        if (index < 0) return null
        return BoolNode.Var(index)
    }

    /**
     * Computes the predicate value for a row from clause assignments.
     * Uses an AST over clauses when possible (respecting Python's precedence rules);
     * otherwise falls back to the previous heuristic for backward compatibility.
     */
    private fun computePredicateValue(predicate: Predicate, assignments: Map<String, Boolean>): Boolean {
        val values = predicate.clauses.map { assignments[it.id]!! }.toBooleanArray()
        if (values.size == 1) return values[0]

        val ast = parsePredicateAstInternal(predicate.expression, predicate.clauses)
        if (ast != null) {
            fun eval(node: BoolNode): Boolean = when (node) {
                is BoolNode.Var -> values[node.index]
                is BoolNode.And -> eval(node.left) && eval(node.right)
                is BoolNode.Or -> eval(node.left) || eval(node.right)
            }
            return eval(ast)
        }

        // Fallback: infer from expression string (only when parsing failed entirely)
        val expr = predicate.expression
        return if (" or " in expr && " and " !in expr) {
            values.reduce { a, b -> a || b }
        } else {
            values.reduce { a, b -> a && b }
        }
    }

    /**
     * Generates a complete truth table for a predicate.
     * For n clauses, generates 2^n rows.
     */
    fun generateTruthTable(predicate: Predicate): TruthTable {
        val clauseIds = predicate.clauses.map { it.id }
        val rows = mutableListOf<TruthTableRow>()

        // Generate all possible combinations of clause values
        val numRows = 1 shl clauseIds.size  // 2^n
        for (rowNum in 1..numRows) {
            val assignments = mutableMapOf<String, Boolean>()

            // Generate binary representation
            for ((index, clauseId) in clauseIds.withIndex()) {
                val bitPosition = clauseIds.size - 1 - index
                val bitValue = (rowNum - 1) and (1 shl bitPosition)
                assignments[clauseId] = bitValue != 0
            }

            // Compute predicate value from clause assignments.
            // Single-clause: predicate value equals the clause value.
            // Multi-clause: infer AND/OR from expression and combine (so CACC/GACC/RACC get valid pairs).
            val predicateValue = computePredicateValue(predicate, assignments)
            rows.add(
                TruthTableRow(
                    clauseAssignments = assignments,
                    predicateValue = predicateValue,
                    rowNumber = rowNum
                )
            )
        }

        return TruthTable(predicate, rows)
    }

    /**
     * Generates Python code to populate a truth table at runtime.
     * This evaluates all clause combinations and fills in predicate values.
     * Note: This is a simplified version - full implementation would need
     * to actually set variable values to achieve each clause combination.
     *
     * @param paramNames Parameter names of the function under test, forwarded to predicate evaluators.
     */
    fun generateTruthTablePopulator(predicate: Predicate, paramNames: List<String>): String {
        val clauseIds = predicate.clauses.map { it.id }
        val numRows = 1 shl clauseIds.size
        val params = paramNames.joinToString(", ")

        val sb = StringBuilder()
        sb.appendLine("def populate_truth_table_${predicateShortId(predicate.id)}($params):")
        sb.appendLine("    \"\"\"")
        sb.appendLine("    Populates truth table for predicate: ${predicate.expression}")
        sb.appendLine("    Returns a list of tuples: (clause_assignments_dict, predicate_value)")
        sb.appendLine("    ")
        sb.appendLine("    Note: This function evaluates the predicate for all possible")
        sb.appendLine("    combinations of clause values. In practice, you may need to")
        sb.appendLine("    set up the test environment to achieve each combination.")
        sb.appendLine("    \"\"\"")
        sb.appendLine("    truth_table = []")
        sb.appendLine()
        sb.appendLine("    # Generate all ${numRows} possible combinations")
        sb.appendLine("    for row_num in range($numRows):")
        sb.appendLine("        # Decode row_num into clause assignments")
        for ((index, clauseId) in clauseIds.withIndex()) {
            val bitPosition = clauseIds.size - 1 - index
            val shortId = clauseShortId(clauseId)
            sb.appendLine("        clause_${shortId}_val = bool((row_num >> ${bitPosition}) & 1)")
        }
        sb.appendLine()
        sb.appendLine("        # Build clause assignments dictionary")
        sb.appendLine("        clause_assignments = {")
        for (clauseId in clauseIds) {
            sb.appendLine("            '${clauseId}': clause_${clauseShortId(clauseId)}_val,")
        }
        sb.appendLine("        }")
        sb.appendLine()
        sb.appendLine("        # Evaluate predicate with these clause values")
        sb.appendLine("        # Note: This requires the actual variables to be set accordingly")
        sb.appendLine("        try:")
        sb.appendLine("            # TODO: Set up environment so clauses evaluate to clause_*_val")
        sb.appendLine("            predicate_value = evaluate_predicate_${predicateShortId(predicate.id)}($params)")
        sb.appendLine("            truth_table.append((clause_assignments, predicate_value))")
        sb.appendLine("        except Exception as e:")
        sb.appendLine("            # If evaluation fails, mark as False")
        sb.appendLine("            truth_table.append((clause_assignments, False))")
        sb.appendLine()
        sb.appendLine("    return truth_table")
        sb.appendLine()
        sb.appendLine()

        return sb.toString()
    }
}
