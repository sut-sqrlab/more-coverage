package edu.sharif.sqrlab.more_coverage.logic.models

import com.intellij.psi.PsiElement

/**
 * Represents a clause in a predicate.
 * A clause is a predicate that does not contain any logical operators.
 * Examples: "a > b", "C", "p(x)", "x == y"
 */
data class Clause(
    val id: String,
    val expression: String,  // The text representation of the clause
    val psiElement: PsiElement? = null,  // Reference to the PSI element
    val lineNumber: Int? = null
) {
    override fun toString(): String = expression
}

/**
 * Represents a boolean predicate (logical expression).
 * A predicate contains one or more clauses connected by logical operators.
 * Examples: "a > b", "(a > b) or C", "((a > b) or C) and p(x)"
 */
data class Predicate(
    val id: String,
    val expression: String,  // The full text representation
    val clauses: List<Clause>,  // All clauses in this predicate
    val psiElement: PsiElement? = null,  // Reference to the PSI element (e.g., PyIfStatement)
    val lineNumber: Int? = null
) {
    override fun toString(): String = expression
}

/**
 * Represents a truth assignment to clauses.
 * Maps clause IDs to their boolean values.
 */
typealias ClauseAssignment = Map<String, Boolean>

/**
 * Represents a test requirement for logic coverage.
 * Contains the clause assignments needed and what should be verified.
 */
data class LogicTestRequirement(
    val predicateId: String,
    val clauseAssignments: ClauseAssignment,
    val expectedPredicateValue: Boolean? = null,  // null means "don't care"
    val majorClauseId: String? = null,  // For ACC/ICC criteria
    val expectedMajorClauseValue: Boolean? = null,  // For ACC/ICC criteria
    val description: String  // Human-readable description
)
