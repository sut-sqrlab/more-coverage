"""
Complex predicate examples for testing advanced clause parsing.
These functions test edge cases and complex expression structures.
"""


def negation_predicate(a, b):
    """Predicate with negation operator."""
    if not (a > b):
        return a
    return b


def chained_comparisons(x, y, z):
    """Chained comparison operators (Python-specific)."""
    if x < y < z:
        return True
    return False


def membership_operators(item, container):
    """Predicate with membership operators."""
    if item in container or item not in container:
        return True
    return False


def identity_operators(obj1, obj2):
    """Predicate with identity operators."""
    if obj1 is obj2 or obj1 is not obj2:
        return True
    return False


def attribute_access(obj):
    """Predicate with attribute access."""
    if obj is not None and obj.value > 0:
        return obj.value
    return 0


def method_call_predicate(obj, threshold):
    """Predicate with method calls."""
    if obj.is_valid() and obj.get_count() > threshold:
        return True
    return False


def subscript_predicate(arr, index):
    """Predicate with subscript access."""
    if index >= 0 and index < len(arr) and arr[index] > 0:
        return arr[index]
    return 0


def ternary_in_predicate(x, y):
    """Predicate that could be confused with ternary operator."""
    if (x if x > 0 else 0) > y:
        return x
    return y


def lambda_in_predicate(x, y):
    """Predicate with lambda function."""
    check = lambda n: n > 0
    if check(x) and check(y):
        return x + y
    return 0


def generator_expression_predicate(items):
    """Predicate with generator expression."""
    if any(x > 0 for x in items) and all(x < 100 for x in items):
        return True
    return False


def list_comprehension_predicate(numbers):
    """Predicate with list comprehension."""
    if len([x for x in numbers if x > 0]) > 5:
        return True
    return False


def dict_comprehension_predicate(data):
    """Predicate with dictionary comprehension."""
    if len({k: v for k, v in data.items() if v > 0}) > 0:
        return True
    return False


def nested_function_calls(x, y):
    """Predicate with nested function calls."""
    def get_value(n):
        return abs(n)
    
    if get_value(x) > get_value(y) and get_value(x) != 0:
        return x
    return y


def short_circuit_behavior(a, b, c):
    """Predicate testing short-circuit evaluation."""
    # This tests that we correctly identify clauses even with short-circuit semantics
    if a is not None and a.value > 0 and b is not None and b.value < 10:
        return a.value + b.value
    return 0


def complex_nested_predicate(a, b, c, d, e):
    """Very complex nested predicate."""
    if ((a > b) or (c < d)) and ((a != c) or (b != d)) and (e == 0):
        return True
    elif (a == b) and (c == d) and (e != 0):
        return False
    else:
        return None
