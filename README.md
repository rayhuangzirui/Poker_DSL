# PokerDSL — Parser & AST (ANTLR4)

PokerDSL is a domain-specific language for describing poker players, strategies, games, and hands.  
This repository includes the **ANTLR4 lexer/parser grammar** and a **Java-based parse-to-AST pipeline** that converts DSL scripts into a typed AST for downstream execution.

---

## What I built

### 1) Language grammar (ANTLR4)
- `PokerLexer.g4` and `PokerParser.g4`
- Designed tokenization rules and parsing rules to support:
    - **Statements:** `CREATE PLAYER`, `CREATE STRATEGY`, `CREATE GAME`, `CREATE HAND`, `USE STRATEGY`, `SIMULATE HANDS`, `SIMULATE GAMES`, `REPORT`
    - **Strategy logic:** `if / else if / else`, conditions, logical operators (`AND`, `OR`)
    - **Actions:** `fold`, `call`, `bet`, `all in`, `use <strategy>`, `set(attribute, value|expression)`
    - **Comparisons:** `> < >= <= == !=`
    - **Arithmetic expressions:** `+ - * /`
    - **Card tokens:** ranks + suits (e.g., `10H`, `AS`, `7D`)

### 2) Parse → AST (Java Visitor)
- `ParseToASTVisitor` that maps parse trees into a typed AST
- Built AST nodes representing major constructs, including:
    - Program / statements
    - CreatePlayer (attributes)
    - CreateStrategy (block statements, composite conditions/actions)
    - CreateGame / CreateHand (players, balances, cards)
    - SimulateHands / SimulateGames (end conditions)
    - Report / UseStrategy
- Ensured AST preserves structure needed by downstream components (e.g., composite actions, nested conditionals)

---

## Run Instructions (IntelliJ + ANTLR4)

This project uses **ANTLR4** to generate the lexer/parser for the Poker DSL. If the generated classes are not recognized by the IDE, you may see errors such as `PokerParser` not found.

### Prerequisites
- **JDK** installed and configured in IntelliJ (e.g., JDK 17+)
- **ANTLR4** available (IntelliJ ANTLR plugin, or ANTLR tool JAR configured for code generation)
- IntelliJ IDEA (recommended)

---

### 1) Generate ANTLR Recognizers
1. Open the grammar files:
  - `src/parser/PokerLexer.g4`
  - `src/parser/PokerParser.g4`

2. For **each** file:
  - Right-click → **Generate ANTLR Recognizer**

3. After generation, IntelliJ will output generated sources under:
  - `gen/parser` (generated Java sources)

4. Mark the generated folder so IntelliJ treats it as source code:
  - Right-click `gen` → **Mark Directory as → Generated Sources Root**

---

### 2) Run the Program
Run the entry point:

- `src/ui/Main.java`

When the program starts, it will prompt for a DSL script filename (entered via stdin):

Example:
```text
Please enter the file name
integration_test_input_3.txt
Executing: integration_test_input_3.txt
REPORT: ...
```

### 3) DSL Script Location and Output

Sample DSL scripts are provided in:

- `test/resources/`

You can also add your own DSL script files there, detailed grammar rules are in `src/parser/PokerParser.g4`.

You can also check DSL_Documentation.pdf for more details on the language syntax.

To print results to the command line, the DSL script must end with the `REPORT` keyword (e.g., `REPORT game1`). If `REPORT` is omitted, the simulation may still run, but no report will be printed to stdout.