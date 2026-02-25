# Sample Python Functions for Logic Coverage Testing

This directory contains sample Python functions designed to test the logic coverage extraction and test generation
capabilities of the More-Coverage PyCharm plugin.

## Overview

These samples demonstrate various predicate structures and clause types that can be extracted and tested using semantic
logic coverage criteria as defined in "Introduction to Software Testing" (2nd Edition), Chapters 8.1, 8.3, and 8.4.

- **Chapter 8.1**: Semantic Logic Coverage Criteria (Active) - Basic predicate and clause coverage
- **Chapter 8.3**: Structural Logic Coverage of Programs - Applying criteria to actual program code
- **Chapter 8.4**: Specification-Based Logic Coverage - Applying criteria to specifications and preconditions

## Files

### `simple_predicates.py`

Contains basic predicate examples suitable for understanding fundamental concepts:

- **`simple_if(x, y)`** - Single clause predicate (`x > y`)
- **`multiple_clauses(a, b, c)`** - Three clauses connected with AND (`(a > 0) and (b < 10) and (c != 5)`)
- **`or_conditions(x, y, z)`** - Three clauses connected with OR (`x == 0 or y == 0 or z == 0`)
- **`complex_predicate(a, b, c, d)`** - Mixed AND/OR operators with precedence
- **`nested_conditions(x, y, z)`** - Nested if statements creating multiple predicates
- **`while_loop_predicate(n, threshold)`** - While loop with compound condition (`i < n and i < threshold`)
- **`boolean_variables(flag1, flag2, flag3)`** - Boolean variables as clauses (`flag1 and flag2 or flag3`)
- **`function_call_predicate(x, y)`** - Function calls as clauses (`is_positive(x) and is_positive(y)`)
- **`comparison_operators(a, b, c)`** - Various comparison operators (`==`, `!=`, `<`, `>`, `<=`, `>=`)
- **`mixed_operators(x, y, z, w)`** - Complex predicate with parentheses and mixed operators

### `complex_predicates.py`

Contains advanced predicate examples testing edge cases and complex expression structures:

- **`negation_predicate(a, b)`** - Negation operator (`not (a > b)`)
- **`chained_comparisons(x, y, z)`** - Python chained comparisons (`x < y < z`)
- **`membership_operators(item, container)`** - Membership operators (`in`, `not in`)
- **`identity_operators(obj1, obj2)`** - Identity operators (`is`, `is not`)
- **`attribute_access(obj)`** - Attribute access in predicates (`obj.value > 0`)
- **`method_call_predicate(obj, threshold)`** - Method calls (`obj.is_valid() and obj.get_count() > threshold`)
- **`subscript_predicate(arr, index)`** - Subscript access (`arr[index] > 0`)
- **`ternary_in_predicate(x, y)`** - Ternary operator in predicate
- **`lambda_in_predicate(x, y)`** - Lambda functions
- **`generator_expression_predicate(items)`** - Generator expressions (`any(x > 0 for x in items)`)
- **`list_comprehension_predicate(numbers)`** - List comprehensions
- **`dict_comprehension_predicate(data)`** - Dictionary comprehensions
- **`nested_function_calls(x, y)`** - Nested function calls
- **`short_circuit_behavior(a, b, c)`** - Short-circuit evaluation scenarios
- **`complex_nested_predicate(a, b, c, d, e)`** - Very complex nested predicates with elif

### `structural_logic_coverage.py` (Section 8.3)

Contains examples demonstrating structural logic coverage applied to actual programs:

- **`Thermostat` class** - Main example from Section 8.3 demonstrating:
    - Complex predicate with internal variables: `(a || (b && c)) && d`
    - Reachability issues (nested predicates)
    - Internal variable problem (controlling `dTemp` indirectly)
    - Predicate Coverage (PC), Clause Coverage (CC), and Active Clause Coverage (CACC) examples

- **`check_it(a, b, c)`** - Example from Section 8.3 Exercise 5 demonstrating predicate transformation issues

- **`two_pred(x, y, z)`** - Example from Section 8.3 Exercise 6 with multiple predicates for RACC and RICC testing

- **`side_effect_predicate(a, b_func)`** - Example from Section 8.3.5 demonstrating side effects in predicates (
  `A && (B || A)`)

- **`predicate_transformation_example(a, b, c)`** - Example from Section 8.3.4 showing why transforming predicates is
  not recommended

- **`complex_nested_predicates(x, y, z, w)`** - Complex nested predicates demonstrating reachability at different
  nesting levels

### `specification_based_logic.py` (Section 8.4)

Contains examples demonstrating specification-based logic coverage, particularly preconditions:

- **`cal(month1, month2, day1, day2, year)`** - Main example from Section 8.4:
    - Calendar method with 11-clause precondition (all ANDs)
    - Demonstrates DNF predicate structure
    - Shows how to test preconditions with logic coverage criteria

- **`Stack` class** - Stack implementation with preconditions:
    - `push()`: `!stackFull() && item is not None`
    - `pop()`: `!stackEmpty()`
    - `peek()`: `!stackEmpty()`

- **`validate_user_input(username, password, email, age)`** - Multiple preconditions connected by AND

- **`process_order(item_count, total_price, discount_code, member_status)`** - Complex precondition with OR

- **`file_operation(filename, mode, buffer_size)`** - File operation with multiple preconditions

- **`database_query(table_name, columns, where_clause, limit)`** - Database query with complex preconditions including
  None checks

- **`api_request(endpoint, method, headers, body)`** - API request with conditional preconditions

## Available Coverage Criteria

The plugin supports all semantic logic coverage criteria from Chapter 8.1:

1. **PC** - Predicate Coverage (Decision Coverage)
    - Requires: Each predicate evaluates to both `true` and `false`

2. **CC** - Clause Coverage (Condition Coverage)
    - Requires: Each clause evaluates to both `true` and `false`

3. **CoC** - Combinatorial Coverage (Multiple Condition Coverage)
    - Requires: All combinations of clause truth values (full truth table)

4. **GACC** - General Active Clause Coverage
    - Requires: Each clause determines the predicate (minor clauses may differ)

5. **CACC** - Correlated Active Clause Coverage (Recommended)
    - Requires: Each clause determines the predicate AND predicate values differ
    - Most practical flavor of ACC

6. **RACC** - Restricted Active Clause Coverage
    - Requires: Each clause determines the predicate with identical minor clauses

7. **GICC** - General Inactive Clause Coverage
    - Requires: Each clause does NOT determine the predicate (4 test cases per clause)

8. **RICC** - Restricted Inactive Clause Coverage
    - Requires: Each clause does NOT determine the predicate with restrictions

## Usage Instructions

### Step 1: Open a Sample Function

1. Open `simple_predicates.py` or `complex_predicates.py` in PyCharm
2. Navigate to any function (e.g., `multiple_clauses`)
3. Place your cursor anywhere inside the function

### Step 2: Generate Tests

You have two options:

**Option A: Generic Action (Recommended)**

1. Press `Alt+Enter` (or right-click → "Show Context Actions")
2. Select **"More coverage: Generate Logic Coverage Tests"**
3. A dialog will appear showing all 9 coverage criteria
4. Select your desired criterion (CACC is recommended for most cases)
5. Click OK

**Option B: Specific Criterion Action**

1. Press `Alt+Enter`
2. Select a specific criterion, e.g., **"More coverage: Generate Correlated Active Clause Coverage (CACC) Tests"**
3. Tests will be generated immediately

### Step 3: Review Generated Tests

1. A new file `test_simple_predicates.py` (or `test_complex_predicates.py`) will be created
2. The file contains:
    - **Preamble**: Evaluator functions for clauses and predicates
    - **Test class**: `unittest.TestCase` subclass
    - **Test methods**: One for each test requirement
    - **Runtime verification**: Code that verifies clause-level behavior

### Step 4: Understand the Generated Code

Each test method includes:

- **Description comments**: Explains what the test verifies
- **Clause setup**: Comments indicating what clause values are needed
- **Clause verification**: Assertions checking clause values
- **Predicate verification**: Assertions checking predicate values
- **ACC/ICC verification**: For active/inactive clause coverage, includes verification that clauses determine (or don't
  determine) predicates

### Step 5: Complete the Tests

The generated tests include `TODO` comments where you need to:

1. Set up variables/conditions to achieve the required clause values
2. Call the function under test with appropriate arguments
3. Add assertions for the function's return value

Example completion:

```python
def test_multiple_clauses_cc_predicate_0_clause_0(self):
    # Set up: a > 0 should be True
    a = 5
    b = 5  # b < 10 should be True
    c = 3  # c != 5 should be True
    
    # Call function
    result = multiple_clauses(a, b, c)
    
    # Verify result
    self.assertEqual(result, 13)  # a + b + c
```

## Example: Testing `multiple_clauses`

For the function:

```python
def multiple_clauses(a, b, c):
    if (a > 0) and (b < 10) and (c != 5):
        return a + b + c
    return 0
```

**Predicate**: `(a > 0) and (b < 10) and (c != 5)`  
**Clauses**:

- `clause_0`: `a > 0`
- `clause_1`: `b < 10`
- `clause_2`: `c != 5`

**For CACC coverage**, the plugin will generate test requirements such as:

- `clause_0 = True` with `clause_1 = True, clause_2 = True` (predicate = True)
- `clause_0 = False` with `clause_1 = True, clause_2 = True` (predicate = False)
- Similar pairs for `clause_1` and `clause_2`

## Troubleshooting

### No predicates found

- Ensure the function contains `if`, `while`, or other control flow statements with conditions
- Check that conditions are boolean expressions

### Clause extraction issues

- Complex expressions may need manual review
- Some Python-specific constructs (like chained comparisons) may be parsed differently
- Check the generated evaluator functions to see how clauses are identified

### Truth table issues

- For predicates with many clauses (>5), Combinatorial Coverage may generate too many tests
- Consider using CACC or RACC instead
- Some test requirements may be infeasible due to program constraints

### Runtime verification

- The generated code includes framework for ACC/ICC verification
- Full verification requires setting up test environments with flipped clause values
- Some verification may need manual completion

## Testing Workflow

1. **Start Simple**: Begin with `simple_predicates.py` functions
2. **Test Extraction**: Verify predicates and clauses are correctly identified
3. **Test Generation**: Generate tests for different criteria
4. **Complete Tests**: Fill in the TODO sections with actual test code
5. **Run Tests**: Execute the generated test file
6. **Verify Coverage**: Check that all requirements are satisfied
7. **Move to Complex**: Test with `complex_predicates.py` for edge cases

## Expected Output Structure

```
test_simple_predicates.py
├── Imports (unittest, coverage, etc.)
├── with_coverage decorator
├── Logic Coverage Runtime Evaluators
│   ├── evaluate_clause_*() functions
│   ├── evaluate_predicate_*() functions
│   └── populate_truth_table_*() functions
└── Test_SimpleIf class
    ├── test_simple_if_pc_predicate_0_0
    ├── test_simple_if_pc_predicate_0_1
    └── ... (more test methods)
```

## References

- **Book**: "Introduction to Software Testing" (2nd Edition) by Ammann & Offutt
- **Chapter 8.1**: Semantic Logic Coverage Criteria (Active)
    - Sections: 8.1.1 through 8.1.6
- **Chapter 8.3**: Structural Logic Coverage of Programs
    - Sections: 8.3.1 through 8.3.5
    - Demonstrates reachability, internal variables, and predicate transformation issues
- **Chapter 8.4**: Specification-Based Logic Coverage
    - Focuses on preconditions, postconditions, and specification predicates

## Notes

- The plugin extracts predicates from `if`, `while`, `for`, and `match` statements
- Clause parsing handles most Python expression types
- Truth tables are generated conceptually; actual evaluation happens at runtime
- Some test requirements may be infeasible (e.g., due to variable dependencies)
- The plugin uses "best effort" approach for infeasible requirements

## Section 8.3 Specific Notes

The `structural_logic_coverage.py` file demonstrates important concepts:

1. **Reachability**: Some predicates are nested and require satisfying outer predicates first
2. **Internal Variables**: Variables like `dTemp` in `Thermostat` must be controlled indirectly through method calls
3. **Predicate Transformation**: Shows why rewriting predicates to eliminate multi-clause predicates is not recommended
4. **Side Effects**: Demonstrates the complexity when predicates contain clauses with side effects

## Section 8.4 Specific Notes

The `specification_based_logic.py` file demonstrates:

1. **Preconditions**: Most specification predicates are DNF (all ANDs) making them simpler to test
2. **Validation**: Preconditions often translate directly to validation checks
3. **Exception Handling**: Precondition violations typically raise exceptions
4. **Multiple Clauses**: Some preconditions have many clauses (e.g., `cal()` has 11 clauses)
