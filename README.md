# More-Coverage

A PyCharm plugin for automatically extracting test requirements and monitoring the correct design of test cases for graph and logic coverage criteria in Python code.

## Overview

More-Coverage is a comprehensive testing tool that helps developers create thorough test suites by automatically generating test cases based on various coverage criteria. The plugin supports both **graph coverage** and **logic coverage** criteria as defined in "Introduction to Software Testing" (2nd Edition) by Ammann & Offutt.

### Project Structure

This project is divided into two main modules:

- **Graph Coverage Module** (`graph/`): Implements control flow graph-based coverage criteria
- **Logic Coverage Module** (`logic/`): Implements semantic logic coverage criteria for predicates and clauses

## Features

### Graph Coverage Criteria

The plugin supports the following graph-based coverage criteria:

1. **Node Coverage** - Covers all nodes (statements) in the control flow graph
2. **Edge Coverage** - Covers all edges (control flow transitions) in the CFG
3. **Edge-Pair Coverage** - Covers all pairs of consecutive edges
4. **Prime Path Coverage** - Covers all maximal prime paths in the CFG

### Logic Coverage Criteria

The plugin implements all **semantic logic coverage criteria** from Chapter 8.1:

1. **PC** - Predicate Coverage (Decision Coverage)
2. **CC** - Clause Coverage (Condition Coverage)
3. **CoC** - Combinatorial Coverage (Multiple Condition Coverage)
4. **GACC** - General Active Clause Coverage
5. **CACC** - Correlated Active Clause Coverage ⭐ (Recommended)
6. **RACC** - Restricted Active Clause Coverage
7. **GICC** - General Inactive Clause Coverage
8. **RICC** - Restricted Inactive Clause Coverage

### Key Capabilities

- ✅ **Automatic Predicate Extraction**: Extracts predicates from `if`, `while`, `for`, and `match` statements
- ✅ **Clause Parsing**: Identifies clauses in complex boolean expressions
- ✅ **Truth Table Generation**: Generates complete truth tables for predicates
- ✅ **Test Requirement Generation**: Creates test requirements based on selected coverage criterion
- ✅ **Runtime Verification**: Generates Python code with clause-level behavior verification
- ✅ **Control Flow Graph Building**: Constructs CFGs from Python functions
- ✅ **Test Case Generation**: Creates `unittest.TestCase` classes with proper structure

## Installation

### Building from Source

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd more-coverage
   ```

2. Configure the plugin for your PyCharm installation:
   - Open `plugin/build.gradle.kts`
   - Update `dependencies.intellijPlatform.local` to point to your PyCharm installation directory
   - Example for macOS:
     ```kotlin
     intellijPlatform {
         local = "/Applications/PyCharm.app/Contents"
     }
     ```

3. Build the plugin (use **JDK 17**; the build fails on JDK 21+ with an unsupported Java version error):
   ```bash
   cd plugin
   # On macOS, force JDK 17 for the build:
   export JAVA_HOME=$(/usr/libexec/java_home -v 17)
   ./gradlew buildPlugin
   ```
   If you see `IllegalArgumentException: 25.0.2` (or similar), Gradle is using a newer JDK—set `JAVA_HOME` to a JDK 17 installation and run the command again.

4. Install the plugin:
   - The plugin JAR will be in `plugin/build/distributions/`
   - Install it via PyCharm: `Settings` → `Plugins` → `⚙️` → `Install Plugin from Disk...`

### Development Setup

1. Open the project in IntelliJ IDEA or PyCharm Professional
2. Import the Gradle project
3. Run the plugin using the "Run Plugin" configuration

## Usage

### Quick Start

1. **Open a Python file** with functions containing predicates (if/while conditions)
2. **Place your cursor** inside a function
3. **Press `Alt+Enter`** (or right-click → "Show Context Actions")
4. **Select a coverage action**:
   - For logic coverage: **"More coverage: Generate Logic Coverage Tests"** (shows dialog)
   - Or choose a specific criterion directly
5. **Review the generated test file** (created as `test_<original_file>.py`)

### Using the Generic Logic Coverage Action

The generic action provides a dialog to select from all 9 logic coverage criteria:

1. Press `Alt+Enter` inside a function
2. Select **"More coverage: Generate Logic Coverage Tests"**
3. Choose your desired criterion from the dialog:
   - **CACC** is recommended for most practical use cases
   - **PC** and **CC** are simpler but less thorough
   - **CoC** generates exhaustive tests (may be impractical for many clauses)
4. Click OK to generate tests

### Understanding Generated Tests

Each generated test file includes:

1. **Imports**: `unittest`, `coverage`, and utility modules
2. **Coverage Decorator**: `@with_coverage` decorator for line coverage verification
3. **Evaluator Functions** (for logic coverage):
   - `evaluate_clause_*()`: Functions to evaluate individual clauses
   - `evaluate_predicate_*()`: Functions to evaluate predicates
   - `populate_truth_table_*()`: Functions to build truth tables at runtime
4. **Test Class**: `unittest.TestCase` subclass
5. **Test Methods**: One for each test requirement

### Completing Generated Tests

The generated tests include `TODO` comments where you need to:

1. **Set up clause values**: Create variables/conditions that make clauses evaluate to required values
2. **Call the function**: Invoke the function under test with appropriate arguments
3. **Add assertions**: Verify the function's return value and behavior

Example:
```python
def test_multiple_clauses_cacc_predicate_0_clause_0_0(self):
    # Set up: clause 'a > 0' should be True
    a = 5
    b = 5  # clause 'b < 10' should be True  
    c = 3  # clause 'c != 5' should be True
    
    # Call function
    result = multiple_clauses(a, b, c)
    
    # Verify result
    self.assertEqual(result, 13)  # a + b + c
```

## Project Structure

```
more-coverage/
├── plugin/
│   ├── src/main/kotlin/edu/sharif/sqrlab/more_coverage/
│   │   ├── graph/                      # Graph coverage module
│   │   │   ├── models/
│   │   │   │   └── ControlFlowGraph.kt
│   │   │   └── builders/
│   │   │       └── ControlFlowGraphBuilder.kt
│   │   ├── logic/                      # Logic coverage module
│   │   │   ├── models/
│   │   │   │   ├── Predicate.kt
│   │   │   │   └── TruthTable.kt
│   │   │   ├── extractors/
│   │   │   │   └── PredicateExtractor.kt
│   │   │   ├── analysis/
│   │   │   │   ├── TruthTableGenerator.kt
│   │   │   │   └── DeterminationCalculator.kt
│   │   │   ├── criteria/
│   │   │   │   └── CoverageCriteria.kt
│   │   │   ├── generators/
│   │   │   │   └── PythonCodeGenerator.kt
│   │   │   └── LogicCoverageTestGenerator.kt
│   │   ├── coverages/
│   │   │   ├── graph/                   # Graph coverage actions
│   │   │   │   ├── NodeCoverage.kt
│   │   │   │   ├── EdgeCoverage.kt
│   │   │   │   ├── EdgePairCoverage.kt
│   │   │   │   └── PrimePathCoverage.kt
│   │   │   └── logic/                   # Logic coverage actions
│   │   │       ├── PredicateCoverage.kt
│   │   │       ├── ClauseCoverage.kt
│   │   │       ├── CombinatorialCoverage.kt
│   │   │       ├── GeneralActiveClauseCoverage.kt
│   │   │       ├── CorrelatedActiveClauseCoverage.kt
│   │   │       ├── RestrictedActiveClauseCoverage.kt
│   │   │       ├── GeneralInactiveClauseCoverage.kt
│   │   │       ├── RestrictedInactiveClauseCoverage.kt
│   │   │       └── GenericLogicCoverage.kt
│   │   ├── models/
│   │   │   └── TestCase.kt              # Shared test case model
│   │   └── AbstractCoverageTestGeneratorAction.kt
│   └── src/main/resources/META-INF/
│       └── plugin.xml                   # Plugin configuration
├── samples/                             # Sample Python functions
│   ├── simple_predicates.py
│   ├── complex_predicates.py
│   └── README.md
└── README.md
```

## Sample Files

The `samples/` directory contains example Python functions for testing:

- **`simple_predicates.py`**: Basic predicate examples (good for learning)
- **`complex_predicates.py`**: Advanced examples with edge cases

See [`samples/README.md`](samples/docs/README.md) for detailed documentation.

## Coverage Criteria Details

### Graph Coverage

Graph coverage criteria are based on control flow graphs (CFGs) extracted from Python functions. The plugin:

- Builds CFGs by analyzing control flow structures (`if`, `while`, `for`, `try/except`, etc.)
- Merges consecutive linear statements into single nodes
- Generates test paths covering nodes, edges, edge-pairs, or prime paths

### Logic Coverage

Logic coverage criteria are based on predicates (boolean expressions) extracted from conditions:

- **Predicates**: Boolean expressions (e.g., `(a > b) or C and p(x)`)
- **Clauses**: Atomic boolean expressions without logical operators (e.g., `a > b`, `C`, `p(x)`)
- **Determination**: A clause "determines" a predicate if flipping the clause changes the predicate value

The plugin implements semantic logic coverage, meaning equivalent predicates produce the same test requirements regardless of syntax.

## Technical Details

### Predicate Extraction

The plugin extracts predicates from:
- `if` statement conditions
- `while` loop conditions
- `for` loop conditions (when applicable)
- `match` statement patterns

### Clause Parsing

Clauses are identified by traversing the expression tree and finding atomic boolean expressions:
- Comparison operations (`>`, `<`, `==`, etc.)
- Boolean variables
- Function calls
- Attribute access (`obj.value`)
- Subscript access (`arr[i]`)
- Negation (`not X`) when X is a simple expression
- Parenthesized expressions (recursively parsed)

### Truth Table Generation

- Generates all `2^n` combinations for `n` clauses
- Predicate values are evaluated at runtime (not compile-time)
- Used for determining clause determination relationships

### Runtime Verification

Generated Python code includes:
- Clause evaluators that can be called independently
- Predicate evaluators
- Assertions verifying clause values match requirements
- Framework for ACC/ICC verification (checking that clauses determine/don't determine predicates)

## Requirements

- **PyCharm**: Professional edition (for plugin development) or Community edition (for using the plugin)
- **Python**: 3.6+ (for running generated tests)
- **Coverage Library**: Generated tests use Python's `coverage` library for line coverage verification

## Limitations

- **Infeasible Requirements**: Some test requirements may be infeasible due to program constraints (e.g., variable dependencies)
- **Complex Expressions**: Very complex Python expressions may require manual review
- **Runtime Evaluation**: Truth tables are populated at runtime; some verification requires manual test completion
- **Short-Circuit Semantics**: Python's short-circuit evaluation is assumed but not explicitly verified

## Contributing

This is a bachelor's project implementing logic coverage criteria from "Introduction to Software Testing" (2nd Edition).

## References

- **Textbook**: "Introduction to Software Testing" (2nd Edition) by Paul Ammann & Jeff Offutt
- **Chapters**: 7 and 8

## Authors

- Logic Coverage Implementation: [amiiirdara]
- Graph Coverage Implementation: [farhadesmzdh]

## Acknowledgments

- Based on concepts from "Introduction to Software Testing" by Ammann & Offutt
- Implemented as part of a bachelor's project at Sharif University of Technology
