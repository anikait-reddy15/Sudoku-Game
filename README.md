# Sudoku AI

## Overview

**Sudoku AI** is a Java desktop application that combines classic Sudoku gameplay with automated puzzle generation, backtracking solutions, hints, and a DeepLearning4J-based AI component.

The application uses JavaFX 25 for the graphical interface and provides multiple difficulty levels, a real-time 9x9 board, validation, hints, and puzzle solving.

[![Java](https://img.shields.io/badge/Java-25%20LTS-orange)](https://openjdk.org/projects/jdk/25/)
[![JavaFX](https://img.shields.io/badge/JavaFX-25-blue)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Maven-3.10.3-red)](https://maven.apache.org/)
[![JUnit](https://img.shields.io/badge/JUnit-5.10.2-green)](https://junit.org/)
[![DeepLearning4J](https://img.shields.io/badge/DeepLearning4J-1.0.0--M2.1-purple)](https://deeplearning4j.konduit.ai/)

### Running Application

<!-- Replace docs/images/sudoku-ai.png with a screenshot of the running application. -->

![Sudoku AI Running Application](docs/images/sudoku-ai.png)

### Examples of Capabilities

1. **Puzzle Generation:** Generate Sudoku puzzles with randomized valid grids and difficulty-based clue ranges.
2. **Unique-Solution Validation:** Verify that generated puzzles contain exactly one valid solution.
3. **Automatic Solving:** Solve puzzles using a constraint-aware backtracking algorithm.
4. **Hint Suggestions:** Suggest the next valid move using the hint model and board state.
5. **Interactive JavaFX UI:** Enter numbers, view fixed clues, receive hints, and solve puzzles through a graphical interface.

---

## Core Architecture

The system uses a modular Maven structure that separates the data model, puzzle generation, solver, AI components, and JavaFX interface.

```mermaid
graph TD
    A[JavaFX Application] --> B[MainController]
    B --> C[BoardView]
    B --> D[PuzzleGenerator]
    B --> E[BacktrackingSolver]
    B --> F[HintEngine]
    D --> G[UniquenessChecker]
    F --> H[SudokuHintModel]
    H --> I[FeatureEncoder]
    H --> J[DeepLearning4J Network]
    E --> K[Sudoku Board Model]
```

### 1. Model Layer

The model layer defines the Sudoku board, cells, moves, and difficulty levels. The `Board` class stores all 81 cells, fixed clues, undo and redo state, and board validation operations.

### 2. Puzzle Generation

`PuzzleGenerator` creates a complete valid grid and removes clues according to the selected difficulty. `UniquenessChecker` limits the removed clues to puzzles that retain exactly one solution.

### 3. Solver

`BacktrackingSolver` implements a constraint-aware depth-first search. It identifies the most constrained empty cell and tests only valid candidates at each step.

### 4. AI Hinting

The AI package prepares board features, trains or loads a DeepLearning4J model, and supplies hint predictions. `HintEngine` exposes the next suggested move to the JavaFX interface.

### 5. User Interface

JavaFX views display the board and controls. FXML defines the layout, CSS provides styling, and `MainController` connects the interface to puzzle generation, solving, and hint services.

---

## Technology Stack

| Component | Technology | Purpose |
| --- | --- | --- |
| **Language** | Java 25 LTS | Application implementation and build target |
| **UI Framework** | JavaFX 25 | Desktop graphical interface |
| **Build Tool** | Maven | Dependency management and build automation |
| **Puzzle Solver** | Backtracking search | Automated solution and step processing |
| **AI Framework** | DeepLearning4J 1.0.0-M2.1 | Hint model training and inference |
| **Native Math Backend** | ND4J Native | Neural-network matrix operations |
| **Testing** | JUnit Jupiter 5.10.2 | Unit testing |
| **Styling** | CSS | JavaFX interface presentation |

---

## Project Structure

```text
Sudoku Game/
├── pom.xml
├── cp.txt
├── README.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/sudokuai/
│   │   │       ├── SudokuApp.java
│   │   │       ├── model/
│   │   │       │   ├── Board.java
│   │   │       │   ├── Cell.java
│   │   │       │   ├── Difficulty.java
│   │   │       │   └── Move.java
│   │   │       ├── solver/
│   │   │       │   ├── SudokuSolver.java
│   │   │       │   ├── BacktrackingSolver.java
│   │   │       │   └── SolverStep.java
│   │   │       ├── generator/
│   │   │       │   ├── PuzzleGenerator.java
│   │   │       │   └── UniquenessChecker.java
│   │   │       ├── ai/
│   │   │       │   ├── HintEngine.java
│   │   │       │   ├── SudokuHintModel.java
│   │   │       │   ├── FeatureEncoder.java
│   │   │       │   └── ModelTrainer.java
│   │   │       └── ui/
│   │   │           ├── MainController.java
│   │   │           ├── BoardView.java
│   │   │           ├── ControlPanelView.java
│   │   │           └── InputEventHandler.java
│   │   └── resources/
│   │       ├── fxml/
│   │       │   └── main-view.fxml
│   │       ├── css/
│   │       │   └── styles.css
│   │       └── models/
│   │           └── sudoku-hint-model.zip
│   └── test/
│       └── java/
│           └── com/sudokuai/
│               ├── solver/
│               │   └── BacktrackingSolverTest.java
│               ├── generator/
│               │   └── PuzzleGeneratorTest.java
│               └── ai/
│                   └── FeatureEncoderTest.java
└── target/
```

---

## Requirements

- Java 25 LTS
- Apache Maven 3.10 or newer
- Windows x86-64 for the configured native dependencies
- Internet access for the initial Maven dependency download

---

## Installation

Clone the repository:

```powershell
git clone https://github.com/anikait-reddy15/Sudoku-Game.git
cd "Sudoku-Game"
```

Set Java 25 as the active JDK:

```powershell
$env:JAVA_HOME="C:\JDKs\jdk-25\jdk-25.0.2"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
java -version
mvn -version
```

Download dependencies and compile:

```powershell
mvn clean compile
```

---

## Running the Application

Compile the project and run it with the generated classpath:

```powershell
mvn compile
$cp = "target\classes;" + (Get-Content cp.txt -Raw).Trim()
java --enable-native-access=ALL-UNNAMED -cp $cp com.sudokuai.SudokuApp
```

Alternative Maven launch:

```powershell
mvn javafx:run
```

---

## Usage Workflow

```mermaid
sequenceDiagram
    participant User
    participant JavaFX_UI
    participant PuzzleGenerator
    participant Solver
    participant HintEngine

    User->>JavaFX_UI: Start application
    JavaFX_UI->>PuzzleGenerator: Generate puzzle
    PuzzleGenerator-->>JavaFX_UI: Return board
    User->>JavaFX_UI: Enter values or request help
    JavaFX_UI->>HintEngine: Request hint
    HintEngine-->>JavaFX_UI: Return suggested move
    User->>JavaFX_UI: Request solution
    JavaFX_UI->>Solver: Solve board
    Solver-->>JavaFX_UI: Return completed board
```

### Typical Actions

1. Choose a difficulty level.
2. Start or regenerate a puzzle.
3. Enter values into editable cells.
4. Request a hint.
5. Request a complete solution.
6. Undo or redo moves where supported.

---

## Running Tests

Run the complete JUnit suite:

```powershell
mvn clean test
```

Run a single test class:

```powershell
mvn -Dtest=BacktrackingSolverTest test
mvn -Dtest=FeatureEncoderTest test
mvn -Dtest=PuzzleGeneratorTest test
```

---

## Design Goals

### 1. Algorithmic Correctness

The generator and solver validate row, column, and 3x3 subgrid constraints before accepting moves or completed solutions.

### 2. Modular Architecture

The model, solver, generator, AI, and UI components remain separated so individual systems can be tested or replaced independently.

### 3. Unique Puzzles

Puzzle generation uses uniqueness checking instead of accepting arbitrary removed clues, preventing ambiguous puzzles.

### 4. Testability

Core functionality is exposed through interfaces and plain Java classes, allowing JUnit tests to cover solving, generation, and feature encoding.

---

## 30-Day Implementation Roadmap

### Week 1 — Complete Core Gameplay

- Finalize board interaction and input validation.
- Add keyboard navigation and note-taking.
- Improve fixed-cell and error-state styling.

### Week 2 — Improve Puzzle Generation

- Tune clue ranges for each difficulty.
- Improve generation performance.
- Add difficulty-specific solver benchmarks.

### Week 3 — Improve AI Hinting

- Add real model training datasets.
- Serialize and reload trained models.
- Blend model predictions with deterministic Sudoku candidates.

### Week 4 — Package and Polish

- Package the application with a native runtime.
- Add persistent settings and save/resume support.
- Improve accessibility and add an application icon.

---

## Future Opportunities

- **Daily Challenges:** Generate a shared puzzle for a daily play mode.
- **Hint Explanations:** Explain logical techniques such as naked singles and hidden singles.
- **Performance Metrics:** Track solve time, mistakes, hints, and undo actions.
- **Advanced AI:** Train on larger puzzle datasets and benchmark prediction accuracy.
- **Native Packaging:** Create Windows MSI or EXE installers.
- **Cloud Scores:** Add optional online leaderboards and player profiles.
