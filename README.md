# AquaFlow — A Water-Flow DSL Interpreter (Java)

**AquaFlow** is a small, statement-based domain-specific language (DSL) for modelling and simulating river water flow over multiple days. It includes a hand-written scanner, recursive-descent parser, and a tree-walking interpreter, inspired by the architecture in *Crafting Interpreters* (Robert Nystrom).

This project was created as part of a **university assignment** (COMP3000 A1) exploring language implementation techniques and a small, domain-specific simulation.

## What you can do with AquaFlow

- Define river sources with a base flow and a rainfall trigger (`root(baseFlow, rainTrigger)`).
- Combine rivers using `+` (adds flows together, modelling tributary confluence).
- Provide daily rainfall values with `rain`.
- Run a multi-day simulation with `simulate`.
- Inspect values with `output`.

## Language overview

### Core statements

- **River definition**
  - `let creek = root(0.01, 0.1);`
  - Meaning: base flow \(0.01\) m³/s; additional runoff only when rainfall exceeds \(0.1\) mm.
- **Combine rivers**
  - `let main = creek + tributary;`
- **Rainfall series**
  - `rain 5.0;`
  - `rain 10.2;`
- **Run simulation**
  - `simulate 3;`
- **Output**
  - `output main;`

## Getting started

### Requirements

- Java (JDK) installed

### Compile

```bash
javac *.java
```

### Run (REPL)

```bash
java AquaFlow
```

### Run a script file

```bash
java AquaFlow example1.aqua
```

## Examples

The repo includes `example1.aqua`, `example2.aqua`, and `example3.aqua` with small AquaFlow programs you can run directly.

## Project structure

- `AquaFlow.java`: entry point (file runner + interactive prompt)
- `Scanner.java`: tokenizes source text into tokens
- `Parser.java`: builds an AST from tokens
- `Expr.java`, `Stmt.java`: AST node definitions (Visitor pattern)
- `Interpreter.java`: executes statements / evaluates expressions + performs simulation
- `Environment.java`: stores variables (river definitions and values)
- `FlowCalculator.java`: domain math for converting rainfall into flow
- `AstPrinter.java`: AST debugging utility
- `Comp3000_a1_document.pdf`: assignment/write-up describing the language and implementation

## Suggested repo description

**Title**: AquaFlow — Water-Flow DSL Interpreter  
**Description**: A Java implementation of a small DSL for modelling rivers, rainfall events, and multi-day water-flow simulation using a hand-written scanner, recursive-descent parser, and tree-walking interpreter (Crafting Interpreters–style).

