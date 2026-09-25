# AquaFlow

[![CI](https://github.com/subham-dahal/aquaflow-dsl-interpreter/actions/workflows/ci.yml/badge.svg)](https://github.com/subham-dahal/aquaflow-dsl-interpreter/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-blue)

AquaFlow is a small domain-specific language for modelling rivers and simulating how rainfall changes their flow over a number of days. I wrote the scanner, parser and interpreter by hand in Java, following the approach from *Crafting Interpreters* by Robert Nystrom.

It started as a university assignment (COMP3000) on language implementation.

```aqua
let creek     = root(0.5, 2.0);   // base flow 0.5 m³/s, extra runoff once rain > 2 mm
let tributary = root(1.2, 5.0);
let main      = creek + tributary;

output main;                      // Output: 1.7

rain 12.0;                        // day 1
rain 3.0;                         // day 2
simulate 2;
```

## How it works

```
source -> Scanner -> tokens -> Parser -> AST -> Interpreter -> output
                                                    |
                                                    +-> FlowCalculator (rainfall to m³/s)
```

- `Scanner` turns the source into tokens, skips `//` comments and reports bad characters with a line number.
- `Parser` is a recursive-descent parser that builds `Stmt`/`Expr` nodes. After a syntax error it skips to the next statement, so you get all the errors in one run instead of just the first.
- `Expr` and `Stmt` are the AST classes, walked using the visitor pattern.
- `Interpreter` evaluates the AST, stores variables in an `Environment` and runs the day-by-day simulation.
- `FlowCalculator` has the domain maths: rain above a river's trigger level turns into extra flow (1 mm over 1 km² is 1000 m³, spread over a day).
- `AstPrinter` prints the tree in a Lisp-style form like `(let main (+ creek tributary))`, which was handy for debugging the parser.

## Language

| Statement | Example | What it does |
|-----------|---------|--------------|
| River | `let creek = root(0.5, 2.0);` | Defines a river with a base flow (m³/s) and a rain trigger (mm) |
| Combine | `let main = creek + tributary;` | Adds flows together. `+` is left-associative and brackets work for grouping |
| Rain | `rain 12.0;` | Adds the next day's rainfall |
| Simulate | `simulate 3;` | Runs N days and prints each river's flow per day |
| Output | `output main;` | Prints a river or a number |

Grammar:

```
program      -> statement* EOF
statement    -> letDecl | outputStmt | rainStmt | simulateStmt | exprStmt
letDecl      -> "let" IDENTIFIER "=" expression ";"
outputStmt   -> "output" expression ";"
rainStmt     -> "rain" primary ";"
simulateStmt -> "simulate" primary ";"
exprStmt     -> expression ";"
expression   -> primary ( "+" primary )*
primary      -> NUMBER | IDENTIFIER | "root" "(" NUMBER "," NUMBER ")" | "(" expression ")"
```

## Running it

You need JDK 17 or newer. Maven doesn't need to be installed because the project includes the Maven wrapper.

**macOS / Linux**

```bash
./mvnw verify                                        # build and run the tests
java -jar target/aquaflow.jar examples/basic-river.aqua
java -jar target/aquaflow.jar                        # interactive prompt
```

**Windows (PowerShell or Command Prompt)**

```powershell
.\mvnw.cmd verify
java -jar target\aquaflow.jar examples\basic-river.aqua
java -jar target\aquaflow.jar
```

There are three example programs in `examples/`:

- `basic-river.aqua`: two rivers joined together and a 3-day simulation
- `river-network.aqua`: several tributaries over a week of mixed weather
- `flow-analysis.aqua`: how rivers with different trigger levels react to light, heavy and extreme rain

## Tests

The JUnit 5 tests are in `src/test/java`. Run them with `./mvnw test`, or `.\mvnw.cmd test` on Windows.

- `ScannerTest`: tokens, number literals, keywords vs identifiers, comments, line numbers, error reporting
- `ParserTest`: tree shape (checked through `AstPrinter`), associativity, grouping, error messages and recovery after an error
- `InterpreterTest`: output formatting, adding rivers, the simulation maths, runtime errors, keeping state between REPL lines
- `FlowCalculatorTest`: rainfall-to-flow conversion and the rolling 10-day rainfall window
- `EnvironmentTest`: variable scoping and undefined variables
- `ExamplesTest`: every program in `examples/` runs without errors

GitHub Actions runs the tests on Linux, Windows and macOS on every push.

## Project layout

```
examples/                  sample .aqua programs
src/main/java/aquaflow/
  AquaFlow.java            entry point (runs a file or starts the prompt)
  Scanner.java             lexer
  Token.java, TokenType.java
  Parser.java              recursive-descent parser
  Expr.java, Stmt.java     AST nodes
  Interpreter.java         evaluator and simulation loop
  Environment.java         variable storage
  FlowCalculator.java      rainfall to flow maths
  AstPrinter.java          prints the AST for debugging
src/test/java/aquaflow/    tests
```
