# Testing Roadmap for More-Coverage Plugin

This document provides a comprehensive step-by-step guide for testing the More-Coverage PyCharm plugin.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Build and Installation](#build-and-installation)
3. [Testing Phase 1: Simple Predicates](#testing-phase-1-simple-predicates)
4. [Testing Phase 2: Complex Predicates](#testing-phase-2-complex-predicates)
5. [Testing Phase 3: Structural Logic Coverage](#testing-phase-3-structural-logic-coverage)
6. [Testing Phase 4: Specification-Based Logic](#testing-phase-4-specification-based-logic)
7. [Testing Phase 5: Graph Coverage](#testing-phase-5-graph-coverage)
8. [Verification Checklist](#verification-checklist)
9. [Troubleshooting](#troubleshooting)

---

## Prerequisites

### 1. Environment Setup

- [ ] **PyCharm Professional** installed (Community Edition may not support all features)
- [ ] **Java Development Kit (JDK)** 11 or higher
- [ ] **Gradle** (will be downloaded automatically if not present)
- [ ] **Python 3.7+** installed
- [ ] **Git** (if cloning from repository)

### 2. Verify Project Structure

```bash
more-coverage/
├── plugin/
│   ├── src/
│   │   └── main/
│   │       ├── kotlin/
│   │       └── resources/
│   └── build.gradle.kts
├── samples/
│   ├── simple_predicates.py
│   ├── complex_predicates.py
│   ├── structural_logic_coverage.py
│   └── specification_based_logic.py
└── README.md
```

### 3. Check Build Configuration

- [ ] Open `plugin/build.gradle.kts`
- [ ] Verify `intellijPlatform.local` points to your PyCharm installation:
  ```kotlin
  intellijPlatform {
      local("/Users/am.daraei/Applications/PyCharm.app")  // Update this path!
  }
  ```

---

## Build and Installation

### Step 1: Build the Plugin

```bash
cd plugin
./gradlew buildPlugin
```

**Expected Output:**
- Build should complete successfully
- Plugin JAR should be created in `plugin/build/distributions/`
- File name: `more-coverage-1.0-SNAPSHOT.zip` or `.jar`

**Verification:**
- [ ] No build errors
- [ ] Plugin artifact created successfully
- [ ] Check file size (should be > 1MB)

### Step 2: Install Plugin in PyCharm

1. **Open PyCharm**
2. **Go to**: `PyCharm` → `Settings` (or `Preferences` on macOS)
3. **Navigate to**: `Plugins`
4. **Click**: `⚙️` (gear icon) → `Install Plugin from Disk...`
5. **Select**: `plugin/build/distributions/more-coverage-1.0-SNAPSHOT.zip`
6. **Click**: `OK`
7. **Restart PyCharm** when prompted

**Verification:**
- [ ] Plugin appears in `Installed` plugins list
- [ ] Plugin is enabled (checkbox checked)
- [ ] No error messages in PyCharm event log

### Step 3: Verify Plugin Registration

1. **Open any Python file** in PyCharm
2. **Place cursor** inside a function with an `if` statement
3. **Press**: `Alt+Enter` (or `⌥+Enter` on macOS)
4. **Look for**: Actions starting with "More coverage:"

**Expected Actions:**
- More coverage: Generate Logic Coverage Tests (Generic)
- More coverage: Generate Predicate Coverage (PC) Tests
- More coverage: Generate Clause Coverage (CC) Tests
- ... (and more)

**Verification:**
- [ ] At least one "More coverage:" action appears
- [ ] Actions are clickable (not grayed out)

---

## Testing Phase 1: Simple Predicates

**Goal**: Verify basic predicate extraction and test generation works correctly.

### Test 1.1: Single Clause Predicate

**File**: `samples/simple_predicates.py`  
**Function**: `simple_if(x, y)`

**Steps:**
1. Open `samples/simple_predicates.py` in PyCharm
2. Navigate to `simple_if` function:
   ```python
   def simple_if(x, y):
       if x > y:
           return x
       return y
   ```
3. Place cursor anywhere inside the function
4. Press `Alt+Enter`
5. Select: **"More coverage: Generate Logic Coverage Tests"**
6. In dialog, select: **PC (Predicate Coverage)**
7. Click `OK`

**Expected Results:**
- [ ] New file created: `test_simple_predicates.py`
- [ ] File contains test class: `TestSimpleIf`
- [ ] Test class has 2 test methods (one for True, one for False)
- [ ] Each test method has:
  - Comments describing what it tests
  - Clause evaluation code
  - Predicate evaluation code
  - TODO comments for completing the test

**Verify Generated Code:**
```python
# Should contain:
- evaluate_clause_0() function
- evaluate_predicate_0() function
- test_simple_if_pc_predicate_0_0()  # True case
- test_simple_if_pc_predicate_0_1()  # False case
```

### Test 1.2: Multiple Clauses with AND

**Function**: `multiple_clauses(a, b, c)`

**Steps:**
1. Navigate to `multiple_clauses` function
2. Generate tests with **CACC** criterion
3. Review generated test file

**Expected Results:**
- [ ] Predicate correctly identified: `(a > 0) and (b < 10) and (c != 5)`
- [ ] Three clauses extracted: `a > 0`, `b < 10`, `c != 5`
- [ ] Test methods generated for CACC (should have ~6-8 test methods)
- [ ] Each test method includes clause assignments

**Verification Checklist:**
- [ ] Clause evaluator functions generated correctly
- [ ] Truth table structure present (conceptual)
- [ ] Test requirements match CACC definition
- [ ] Each test has clear comments

### Test 1.3: OR Conditions

**Function**: `or_conditions(x, y, z)`

**Steps:**
1. Navigate to `or_conditions` function
2. Generate tests with **CC** (Clause Coverage)
3. Review generated tests

**Expected Results:**
- [ ] Predicate: `x == 0 or y == 0 or z == 0`
- [ ] Three clauses extracted
- [ ] Tests cover each clause being True and False

### Test 1.4: Generic Action Dialog

**Function**: Any function from `simple_predicates.py`

**Steps:**
1. Select any function
2. Press `Alt+Enter`
3. Select: **"More coverage: Generate Logic Coverage Tests"**
4. Verify dialog appears with all 9 criteria

**Expected Dialog Contents:**
- [ ] PC - Predicate Coverage
- [ ] CC - Clause Coverage
- [ ] CoC - Combinatorial Coverage
- [ ] GACC - General Active Clause Coverage
- [ ] CACC - Correlated Active Clause Coverage
- [ ] RACC - Restricted Active Clause Coverage
- [ ] GICC - General Inactive Clause Coverage
- [ ] RICC - Restricted Inactive Clause Coverage

**Verification:**
- [ ] All 9 criteria listed
- [ ] Radio buttons work correctly
- [ ] OK button generates tests
- [ ] Cancel button closes dialog without generating

---

## Testing Phase 2: Complex Predicates

**Goal**: Verify plugin handles complex Python expressions correctly.

### Test 2.1: Negation Operator

**File**: `samples/complex_predicates.py`  
**Function**: `negation_predicate(a, b)`

**Steps:**
1. Open `complex_predicates.py`
2. Navigate to `negation_predicate`
3. Generate tests with **PC**

**Expected Results:**
- [ ] Predicate extracted: `not (a > b)`
- [ ] Clause correctly identified (may be `a > b` or `not (a > b)` depending on parsing)
- [ ] Tests generated successfully

### Test 2.2: Chained Comparisons

**Function**: `chained_comparisons(x, y, z)`

**Steps:**
1. Navigate to function
2. Generate tests with **CC**

**Expected Results:**
- [ ] Predicate: `x < y < z`
- [ ] Clauses extracted (may be parsed as single clause or multiple)
- [ ] Tests generated

**Note**: Python chained comparisons are complex - verify how they're parsed.

### Test 2.3: Membership Operators

**Function**: `membership_operators(item, container)`

**Steps:**
1. Navigate to function
2. Generate tests with **CACC**

**Expected Results:**
- [ ] Predicate contains `in` or `not in` operators
- [ ] Clauses extracted correctly
- [ ] Tests generated

### Test 2.4: Attribute Access

**Function**: `attribute_access(obj)`

**Steps:**
1. Navigate to function
2. Generate tests

**Expected Results:**
- [ ] Predicate: `obj.value > 0`
- [ ] Clause extracted: `obj.value > 0`
- [ ] Tests generated

### Test 2.5: Method Calls

**Function**: `method_call_predicate(obj, threshold)`

**Steps:**
1. Navigate to function
2. Generate tests

**Expected Results:**
- [ ] Predicate contains method calls: `obj.is_valid()`, `obj.get_count()`
- [ ] Clauses extracted
- [ ] Tests generated

**Verification:**
- [ ] Generated evaluator functions handle method calls correctly
- [ ] Runtime evaluation code is appropriate

---

## Testing Phase 3: Structural Logic Coverage

**Goal**: Test plugin with real-world program examples from Section 8.3.

### Test 3.1: Thermostat Class - Main Predicate

**File**: `samples/structural_logic_coverage.py`  
**Class**: `Thermostat`  
**Method**: `turn_heater_on()`

**Steps:**
1. Open `structural_logic_coverage.py`
2. Navigate to `turn_heater_on()` method
3. Generate tests with **CACC**

**Expected Predicate:**
```python
((self.cur_temp < d_temp - self.threshold_diff) or 
 (self.override and (self.cur_temp < self.over_temp - self.threshold_diff))) and 
(self.time_since_last_run > self.min_lag)
```

**Simplified**: `(a || (b && c)) && d`

**Expected Results:**
- [ ] Predicate correctly extracted
- [ ] Four clauses identified:
  - `a`: `cur_temp < d_temp - threshold_diff`
  - `b`: `override`
  - `c`: `cur_temp < over_temp - threshold_diff`
  - `d`: `time_since_last_run > min_lag`
- [ ] Test methods generated (should be ~6-8 for CACC)
- [ ] Each test includes setup for `Thermostat` instance

**Verification Checklist:**
- [ ] Generated tests include `Thermostat()` instantiation
- [ ] Tests set up instance variables correctly
- [ ] Evaluator functions handle instance variables
- [ ] Comments explain what each test verifies

### Test 3.2: Nested Predicates

**Function**: `complex_nested_predicates(x, y, z, w)`

**Steps:**
1. Navigate to function
2. Generate tests with **PC** (to see all predicates)

**Expected Results:**
- [ ] Multiple predicates extracted (one per `if` statement)
- [ ] Tests generated for each predicate
- [ ] Nested structure preserved in test organization

### Test 3.3: Multiple Predicates

**Function**: `two_pred(x, y, z)`

**Steps:**
1. Navigate to function
2. Generate tests with **RACC**

**Expected Results:**
- [ ] Two predicates extracted:
  - `x > 0 and y > 0`
  - `z > 0`
- [ ] Tests generated for both predicates
- [ ] Test class organized by predicate

---

## Testing Phase 4: Specification-Based Logic

**Goal**: Test plugin with specification examples from Section 8.4.

### Test 4.1: Calendar Method - DNF Predicate

**File**: `samples/specification_based_logic.py`  
**Function**: `cal(month1, month2, day1, day2, year)`

**Steps:**
1. Open `specification_based_logic.py`
2. Navigate to `cal()` function
3. Generate tests with **CACC**

**Expected Predicate:**
All ANDs (DNF form):
```python
(month1 >= 1) and (month1 <= 12) and (month2 >= 1) and 
(month2 <= 12) and (day1 >= 1) and (day1 <= 31) and 
(day2 >= 1) and (day2 <= 31) and (year >= 1) and 
(year <= 10000) and (month1 <= month2)
```

**Expected Results:**
- [ ] **11 clauses** extracted correctly
- [ ] All clauses are simple comparisons
- [ ] Tests generated (should be ~12-22 for CACC with 11 clauses)
- [ ] Each test includes parameter setup

**Verification:**
- [ ] Clause evaluator functions handle all 11 clauses
- [ ] Test methods are well-organized
- [ ] Comments explain precondition violations

### Test 4.2: Stack Class - Multiple Methods

**Class**: `Stack`  
**Methods**: `push()`, `pop()`, `peek()`

**Steps:**
1. Navigate to `Stack` class
2. Test `push()` method with **CC**
3. Test `pop()` method with **PC**
4. Test `peek()` method with **PC**

**Expected Results:**
- [ ] Each method's predicate extracted correctly
- [ ] Tests generated for each method separately
- [ ] Test classes organized by method

### Test 4.3: Complex Preconditions

**Function**: `process_order(item_count, total_price, discount_code, member_status)`

**Steps:**
1. Navigate to function
2. Generate tests with **CACC**

**Expected Predicate:**
```python
(item_count > 0 and total_price > 0) or 
(discount_code is not None and member_status == "premium")
```

**Expected Results:**
- [ ] Predicate with OR correctly extracted
- [ ] Four clauses identified
- [ ] Tests generated covering OR logic

---

## Testing Phase 5: Graph Coverage

**Goal**: Verify graph coverage criteria work correctly.

### Test 5.1: Simple Function - Node Coverage

**Steps:**
1. Create a simple Python function with control flow:
   ```python
   def test_function(x):
       if x > 0:
           return x + 1
       else:
           return x - 1
   ```
2. Place cursor in function
3. Press `Alt+Enter`
4. Select: **"More coverage: Generate Node Coverage Tests"**

**Expected Results:**
- [ ] Test file generated
- [ ] Tests cover all statements (nodes)
- [ ] CFG built correctly

### Test 5.2: Edge Coverage

**Steps:**
1. Use same function
2. Select: **"More coverage: Generate Edge Coverage Tests"**

**Expected Results:**
- [ ] Tests cover all edges
- [ ] More tests than Node Coverage (if applicable)

### Test 5.3: Complex Control Flow

**Steps:**
1. Use function with loops and multiple branches
2. Test with **Edge-Pair Coverage**

**Expected Results:**
- [ ] CFG built correctly
- [ ] Edge pairs identified
- [ ] Tests generated

---

## Verification Checklist

### General Verification

For each generated test file, verify:

- [ ] **File Structure**:
  - [ ] Imports present (`unittest`, `coverage`, etc.)
  - [ ] `with_coverage` decorator present
  - [ ] Test class extends `unittest.TestCase`
  - [ ] Test methods follow naming convention

- [ ] **Evaluator Functions**:
  - [ ] `evaluate_clause_*()` functions for each clause
  - [ ] `evaluate_predicate_*()` functions for each predicate
  - [ ] `populate_truth_table_*()` functions (for logic coverage)

- [ ] **Test Methods**:
  - [ ] Each test method has descriptive name
  - [ ] Comments explain what the test verifies
  - [ ] TODO comments guide test completion
  - [ ] Assertions for clause values
  - [ ] Assertions for predicate values

- [ ] **Code Quality**:
  - [ ] No syntax errors
  - [ ] Proper indentation
  - [ ] Clear variable names
  - [ ] Helpful comments

### Logic Coverage Specific

- [ ] **Predicate Extraction**:
  - [ ] All predicates identified correctly
  - [ ] Predicate expressions match source code
  - [ ] Line numbers referenced correctly

- [ ] **Clause Extraction**:
  - [ ] All clauses identified
  - [ ] Clause expressions are valid Python
  - [ ] Complex expressions parsed correctly

- [ ] **Coverage Criteria**:
  - [ ] Test requirements match criterion definition
  - [ ] Correct number of tests generated
  - [ ] Test requirements are feasible (when possible)

### Graph Coverage Specific

- [ ] **CFG Building**:
  - [ ] All nodes identified
  - [ ] All edges identified
  - [ ] Control flow correctly represented

- [ ] **Test Generation**:
  - [ ] Tests cover required nodes/edges
  - [ ] Test paths are valid
  - [ ] Expected outputs specified

---

## Troubleshooting

### Problem: Plugin actions don't appear

**Possible Causes:**
- Plugin not installed correctly
- Plugin not enabled
- PyCharm version incompatible

**Solutions:**
1. Check `Settings` → `Plugins` → `Installed`
2. Ensure plugin is enabled
3. Restart PyCharm
4. Check PyCharm version compatibility

### Problem: Build fails

**Possible Causes:**
- Incorrect PyCharm path in `build.gradle.kts`
- JDK version incompatible
- Gradle issues

**Solutions:**
1. Verify PyCharm path in `build.gradle.kts`
2. Check JDK version: `java -version`
3. Try: `./gradlew clean buildPlugin`
4. Check Gradle wrapper version

### Problem: No predicates found

**Possible Causes:**
- Function has no control flow statements
- PSI parsing issues
- Plugin bug

**Solutions:**
1. Verify function has `if`, `while`, or `for` statements
2. Check function syntax is valid Python
3. Try simpler function first
4. Check PyCharm event log for errors

### Problem: Generated tests have syntax errors

**Possible Causes:**
- Code generation bug
- Python version incompatibility
- Expression parsing issues

**Solutions:**
1. Check Python version
2. Review generated code for obvious errors
3. Try simpler predicate first
4. Report bug with example

### Problem: Tests don't run correctly

**Possible Causes:**
- Incomplete test code (TODOs not filled)
- Missing dependencies
- Runtime evaluation issues

**Solutions:**
1. Complete TODO sections in generated tests
2. Install required packages (`coverage`, `unittest`)
3. Check Python path configuration
4. Review runtime evaluator functions

### Problem: Wrong number of tests generated

**Possible Causes:**
- Criterion implementation bug
- Infeasible requirements
- Truth table calculation error

**Solutions:**
1. Verify criterion definition
2. Check predicate complexity
3. Compare with manual calculation
4. Review truth table generation

---

## Testing Report Template

After completing tests, document your findings:

```markdown
## Testing Report

**Date**: [Date]
**PyCharm Version**: [Version]
**Plugin Version**: [Version]

### Test Results Summary

| Phase | Tests Passed | Tests Failed | Issues Found |
|-------|--------------|--------------|--------------|
| Phase 1: Simple Predicates | X/Y | Y | [List] |
| Phase 2: Complex Predicates | X/Y | Y | [List] |
| Phase 3: Structural Logic | X/Y | Y | [List] |
| Phase 4: Specification-Based | X/Y | Y | [List] |
| Phase 5: Graph Coverage | X/Y | Y | [List] |

### Critical Issues

1. [Issue description]
2. [Issue description]

### Minor Issues

1. [Issue description]
2. [Issue description]

### Recommendations

- [Recommendation 1]
- [Recommendation 2]
```

---

## Next Steps After Testing

1. **Complete Generated Tests**: Fill in TODO sections
2. **Run Tests**: Execute generated test files
3. **Verify Coverage**: Check that tests achieve desired coverage
4. **Report Issues**: Document any bugs or improvements needed
5. **Refine**: Update plugin based on test findings

---

## Quick Reference

### Keyboard Shortcuts

- `Alt+Enter` (Windows/Linux) / `⌥+Enter` (macOS): Show context actions
- `Ctrl+Space`: Code completion
- `F2`: Navigate to next error

### Important Files

- Plugin source: `plugin/src/main/kotlin/`
- Sample files: `samples/`
- Build output: `plugin/build/distributions/`
- Test output: `test_*.py` (generated in same directory as source)

### Useful Commands

```bash
# Build plugin
cd plugin && ./gradlew buildPlugin

# Clean build
cd plugin && ./gradlew clean buildPlugin

# Run tests (if test framework configured)
cd plugin && ./gradlew test

# Check plugin structure
cd plugin && ./gradlew tasks
```

---

**Good luck with testing! 🚀**
