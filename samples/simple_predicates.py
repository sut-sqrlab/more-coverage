"""
Simple predicate examples for testing logic coverage extraction.
These functions contain various types of predicates for testing.
"""


def simple_if(x, y):
    """Simple if statement with one clause."""
    if x > y:
        return x
    return y


def multiple_clauses(a, b, c):
    """If statement with multiple clauses connected by logical operators."""
    if (a > 0) and (b < 10) and (c != 5):
        return a + b + c
    return 0


def or_conditions(x, y, z):
    """If statement with OR conditions."""
    if x == 0 or y == 0 or z == 0:
        return True
    return False


def complex_predicate(a, b, c, d):
    """Complex predicate with mixed AND/OR operators."""
    if (a > b) or (c < d) and (a != c):
        return True
    return False


def nested_conditions(x, y, z):
    """Nested if statements creating multiple predicates."""
    if x > 0:
        if y < 0:
            if z == 0:
                return 1
            return 2
        return 3
    return 4


def while_loop_predicate(n, threshold):
    """While loop with a predicate condition."""
    i = 0
    while i < n and i < threshold:
        i += 1
    return i


def boolean_variables(flag1, flag2, flag3):
    """Predicate using boolean variables."""
    if flag1 and flag2 or flag3:
        return True
    return False


def function_call_predicate(x, y):
    """Predicate using function calls."""
    def is_positive(n):
        return n > 0
    
    if is_positive(x) and is_positive(y):
        return x * y
    return 0


def comparison_operators(a, b, c):
    """Various comparison operators."""
    if a == b or a != c or a < b or a > c or a <= b or a >= c:
        return True
    return False


def mixed_operators(x, y, z, w):
    """Mixed logical operators with parentheses."""
    if ((x > y) or (z < w)) and (x != z):
        return True
    return False
