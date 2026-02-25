package edu.sharif.sqrlab.more_coverage.logic.extractors

import com.intellij.psi.PsiElement
import com.jetbrains.python.PyTokenTypes
import com.jetbrains.python.psi.*
import edu.sharif.sqrlab.more_coverage.logic.models.Clause
import edu.sharif.sqrlab.more_coverage.logic.models.Predicate
import edu.sharif.sqrlab.more_coverage.graph.builders.getLineNumber

/**
 * Extracts predicates from Python code.
 * Predicates come from:
 * - if conditions
 * - while conditions
 * - for loop conditions (if any)
 * - match case patterns (converted to conditions)
 */
object PredicateExtractor {

    /**
     * Extracts all predicates from a Python function.
     */
    fun extractPredicates(function: PyFunction): List<Predicate> {
        val predicates = mutableListOf<Predicate>()
        extractPredicatesFromStatement(function.statementList, predicates, 0)
        return predicates
    }

    private fun extractPredicatesFromStatement(
        statementList: PyStatementList,
        predicates: MutableList<Predicate>,
        predicateCounter: Int
    ): Int {
        var counter = predicateCounter

        for (stmt in statementList.statements) {
            when (stmt) {
                is PyIfStatement -> {
                    stmt.ifPart.condition?.let { condition ->
                        val predicate = extractPredicateFromExpression(
                            condition,
                            "predicate_${counter++}",
                            stmt
                        )
                        predicates.add(predicate)
                    }
                    // Recursively process nested statements
                    stmt.ifPart.statementList?.let {
                        counter = extractPredicatesFromStatement(it, predicates, counter)
                    }
                    stmt.elsePart?.statementList?.let {
                        counter = extractPredicatesFromStatement(it, predicates, counter)
                    }
                }

                is PyWhileStatement -> {
                    stmt.whilePart?.condition?.let { condition ->
                        val predicate = extractPredicateFromExpression(
                            condition,
                            "predicate_${counter++}",
                            stmt
                        )
                        predicates.add(predicate)
                    }
                    stmt.whilePart?.statementList?.let {
                        counter = extractPredicatesFromStatement(it, predicates, counter)
                    }
                }

                is PyForStatement -> {
                    // For loops don't have explicit conditions, but we could extract
                    // conditions from comprehensions if needed
                    stmt.forPart?.statementList?.let {
                        counter = extractPredicatesFromStatement(it, predicates, counter)
                    }
                }

                is PyTryExceptStatement -> {
                    stmt.tryPart.statementList?.let {
                        counter = extractPredicatesFromStatement(it, predicates, counter)
                    }
                    stmt.exceptParts.forEach { exceptPart ->
                        exceptPart.statementList?.let {
                            counter = extractPredicatesFromStatement(it, predicates, counter)
                        }
                    }
                    stmt.finallyPart?.statementList?.let {
                        counter = extractPredicatesFromStatement(it, predicates, counter)
                    }
                }
            }
        }

        return counter
    }

    /**
     * Extracts a predicate from a PyExpression (condition).
     * This is a simplified version - we'll parse the expression to extract clauses.
     */
    private fun extractPredicateFromExpression(
        expression: PyExpression,
        id: String,
        parentElement: PsiElement
    ): Predicate {
        val expressionText = expression.text
        val clauses = extractClauses(expression)

        return Predicate(
            id = id,
            expression = expressionText,
            clauses = clauses,
            psiElement = expression,
            lineNumber = expression.getLineNumber()
        )
    }

    /**
     * Extracts clauses from a boolean expression.
     * A clause is a predicate without logical operators.
     * We traverse the expression tree to find atomic boolean expressions.
     */
    private fun extractClauses(expression: PyExpression): List<Clause> {
        val clauses = mutableListOf<Clause>()
        extractClausesRecursive(expression, clauses, 0)
        return clauses.distinctBy { it.expression }
    }

    private fun extractClausesRecursive(
        expr: PyExpression,
        clauses: MutableList<Clause>,
        clauseCounter: Int
    ): Int {
        var counter = clauseCounter

        when (expr) {
            is PyBinaryExpression -> {
                val operator = expr.operator
                when (operator) {
                    PyTokenTypes.OR_KEYWORD,
                    PyTokenTypes.AND_KEYWORD -> {
                        // This is a logical operator - recurse into both sides
                        expr.leftExpression?.let {
                            counter = extractClausesRecursive(it, clauses, counter)
                        }
                        expr.rightExpression?.let {
                            counter = extractClausesRecursive(it, clauses, counter)
                        }
                    }

                    else -> {
                        // This is a comparison or other binary operation - it's a clause
                        val clauseId = "clause_${counter++}"
                        clauses.add(
                            Clause(
                                id = clauseId,
                                expression = expr.text,
                                psiElement = expr,
                                lineNumber = expr.getLineNumber()
                            )
                        )
                    }
                }
            }

            is PyPrefixExpression -> {
                // Handle negation (not)
                val operator = expr.operator
                when (operator) {
                    PyTokenTypes.NOT_KEYWORD -> {
                        // For "not X", X is the clause (the negation is part of the predicate structure)
                        expr.operand?.let {
                            // If operand is a simple expression, treat "not X" as a clause
                            // Otherwise, recurse into the operand
                            if (it is PyReferenceExpression || it is PyBoolLiteralExpression ||
                                it is PyCallExpression || it is PyBinaryExpression
                            ) {
                                // Treat "not <simple_expr>" as a clause
                                val clauseId = "clause_${counter++}"
                                clauses.add(
                                    Clause(
                                        id = clauseId,
                                        expression = expr.text, // Include "not" in the clause
                                        psiElement = expr,
                                        lineNumber = expr.getLineNumber()
                                    )
                                )
                            } else {
                                counter = extractClausesRecursive(it, clauses, counter)
                            }
                        }
                    }

                    else -> {
                        // Other prefix operators - recurse
                        expr.operand?.let {
                            counter = extractClausesRecursive(it, clauses, counter)
                        }
                    }
                }
            }

            is PyBoolLiteralExpression -> {
                // Boolean literal - it's a clause
                val clauseId = "clause_${counter++}"
                clauses.add(
                    Clause(
                        id = clauseId,
                        expression = expr.text,
                        psiElement = expr,
                        lineNumber = expr.getLineNumber()
                    )
                )
            }

            is PyReferenceExpression -> {
                // Variable name or attribute access - it's a clause (could be a boolean variable)
                val clauseId = "clause_${counter++}"
                clauses.add(
                    Clause(
                        id = clauseId,
                        expression = expr.text,
                        psiElement = expr,
                        lineNumber = expr.getLineNumber()
                    )
                )
            }

            is PyCallExpression -> {
                // Function call - it's a clause
                val clauseId = "clause_${counter++}"
                clauses.add(
                    Clause(
                        id = clauseId,
                        expression = expr.text,
                        psiElement = expr,
                        lineNumber = expr.getLineNumber()
                    )
                )
            }

            is PyParenthesizedExpression -> {
                // Parentheses - recurse into the inner expression
                expr.containedExpression?.let {
                    counter = extractClausesRecursive(it, clauses, counter)
                }
            }

            is PySubscriptionExpression -> {
                // Subscript access (e.g., arr[i]) - it's a clause
                val clauseId = "clause_${counter++}"
                clauses.add(
                    Clause(
                        id = clauseId,
                        expression = expr.text,
                        psiElement = expr,
                        lineNumber = expr.getLineNumber()
                    )
                )
            }

            is PyConditionalExpression -> {
                // Ternary operator (x if cond else y) - recurse into condition
                expr.condition?.let {
                    counter = extractClausesRecursive(it, clauses, counter)
                }
            }

            is PyLambdaExpression -> {
                // Lambda expression - treat as clause
                val clauseId = "clause_${counter++}"
                clauses.add(
                    Clause(
                        id = clauseId,
                        expression = expr.text,
                        psiElement = expr,
                        lineNumber = expr.getLineNumber()
                    )
                )
            }

            is PyGeneratorExpression,
            is PyListLiteralExpression,
            is PyDictLiteralExpression,
            is PySetLiteralExpression -> {
                // Comprehensions and literals - treat as clause
                val clauseId = "clause_${counter++}"
                clauses.add(
                    Clause(
                        id = clauseId,
                        expression = expr.text,
                        psiElement = expr,
                        lineNumber = expr.getLineNumber()
                    )
                )
            }

            else -> {
                // Unknown expression type - treat as clause to be safe
                val clauseId = "clause_${counter++}"
                clauses.add(
                    Clause(
                        id = clauseId,
                        expression = expr.text,
                        psiElement = expr,
                        lineNumber = expr.getLineNumber()
                    )
                )
            }
        }

        return counter
    }
}
