# Quick Start Testing Guide

A condensed guide for immediate testing of the More-Coverage plugin.

## 🚀 Quick Setup (5 minutes)

### 1. Build Plugin

```bash
cd plugin
./gradlew buildPlugin
```

### 2. Install Plugin

1. PyCharm → Settings → Plugins
2. ⚙️ → Install Plugin from Disk...
3. Select: `plugin/build/distributions/more-coverage-1.0-SNAPSHOT.zip`
4. Restart PyCharm

### 3. Verify Installation

1. Open any Python file
2. Place cursor in a function with `if` statement
3. Press `Alt+Enter`
4. Look for "More coverage:" actions ✅

---

## 🧪 Quick Test (10 minutes)

### Test 1: Basic Function (2 min)

**File**: `samples/simple_predicates.py`  
**Function**: `simple_if(x, y)`

```python
def simple_if(x, y):
    if x > y:
        return x
    return y
```

**Steps:**

1. Open file, navigate to function
2. `Alt+Enter` → "More coverage: Generate Logic Coverage Tests"
3. Select **PC** → OK
4. Check: `test_simple_predicates.py` created ✅

**Expected**: 2 test methods (True/False cases)

---

### Test 2: Multiple Clauses (3 min)

**Function**: `multiple_clauses(a, b, c)`

```python
def multiple_clauses(a, b, c):
    if (a > 0) and (b < 10) and (c != 5):
        return a + b + c
    return 0
```

**Steps:**

1. Navigate to function
2. `Alt+Enter` → Select **CACC** directly
3. Review generated tests

**Expected**:

- 3 clauses extracted ✅
- ~6-8 test methods ✅
- Each test has clause assignments ✅

---

### Test 3: Generic Dialog (2 min)

**Function**: Any function

**Steps:**

1. `Alt+Enter` → "More coverage: Generate Logic Coverage Tests"
2. Verify dialog shows all 9 criteria ✅
3. Select different criteria, verify tests change ✅

---

### Test 4: Complex Example (3 min)

**File**: `samples/structural_logic_coverage.py`  
**Function**: `Thermostat.turn_heater_on()`

**Steps:**

1. Navigate to method
2. Generate **CACC** tests
3. Verify:
    - 4 clauses extracted ✅
    - Complex predicate parsed ✅
    - Tests include class setup ✅

---

## ✅ Verification Checklist

For each generated test file, check:

- [ ] File created: `test_<original_file>.py`
- [ ] Contains test class: `Test<FunctionName>`
- [ ] Has evaluator functions: `evaluate_clause_*()`, `evaluate_predicate_*()`
- [ ] Test methods have:
    - [ ] Descriptive names
    - [ ] Comments explaining purpose
    - [ ] TODO sections for completion
    - [ ] Assertions for clauses/predicates

---

## 🐛 Common Issues

| Issue                | Solution                                    |
|----------------------|---------------------------------------------|
| Actions don't appear | Restart PyCharm, check plugin enabled       |
| Build fails          | Check PyCharm path in `build.gradle.kts`    |
| No predicates found  | Ensure function has `if`/`while`/`for`      |
| Syntax errors        | Check Python version, review generated code |

---

## 📋 Test Matrix

| Sample File                    | Function                    | Criterion | Expected Tests |
|--------------------------------|-----------------------------|-----------|----------------|
| `simple_predicates.py`         | `simple_if`                 | PC        | 2              |
| `simple_predicates.py`         | `multiple_clauses`          | CACC      | ~6-8           |
| `simple_predicates.py`         | `or_conditions`             | CC        | ~6             |
| `complex_predicates.py`        | `negation_predicate`        | PC        | 2              |
| `structural_logic_coverage.py` | `Thermostat.turn_heater_on` | CACC      | ~6-8           |
| `specification_based_logic.py` | `cal`                       | CACC      | ~12-22         |

---

## 🎯 Success Criteria

✅ **Plugin works correctly if:**

1. Actions appear in context menu
2. Tests generate without errors
3. Predicates and clauses extracted correctly
4. Generated code is syntactically valid
5. Test structure follows unittest conventions

---

## 📚 Full Documentation

For detailed testing instructions, see: **`TESTING_ROADMAP.md`**

---

**Ready to test? Start with Test 1 above! 🚀**
