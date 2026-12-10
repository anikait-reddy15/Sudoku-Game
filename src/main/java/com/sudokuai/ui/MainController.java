package com.sudokuai.ui;

import com.sudokuai.ai.HintEngine;
import com.sudokuai.generator.PuzzleGenerator;
import com.sudokuai.model.Board;
import com.sudokuai.model.Cell;
import com.sudokuai.model.Difficulty;
import com.sudokuai.solver.BacktrackingSolver;
import com.sudokuai.solver.SudokuSolver;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class MainController {

    @FXML
    private BorderPane rootPane;

    @FXML
    private HBox centerContainer;

    @FXML
    private Label statusLabel;

    private BoardView boardView;
    private ControlPanelView controlPanelView;
    private InputEventHandler inputEventHandler;

    private PuzzleGenerator generator;
    private SudokuSolver solver;
    private HintEngine hintEngine;
    private Board currentBoard;

    @FXML
    public void initialize() {
        this.boardView = new BoardView();
        this.controlPanelView = new ControlPanelView();

        centerContainer.getChildren().addAll(boardView, controlPanelView);

        this.inputEventHandler = new InputEventHandler(
                boardView,
                this::handleDigitInput,
                this::handleClearInput,
                this::handleUndo,
                this::handleRedo,
                () -> controlPanelView.getNotesToggle().setSelected(!controlPanelView.getNotesToggle().isSelected())
        );

        boardView.setOnCellSelected((r, c) -> refreshBoard());
        wireControlEvents();

        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, inputEventHandler::handleKeyPressed);
            }
        });
    }

    public void initializeServices(PuzzleGenerator generator, SudokuSolver solver, HintEngine hintEngine) {
        this.generator = generator;
        this.solver = solver;
        this.hintEngine = hintEngine;
        generateNewPuzzle();
    }

    private void wireControlEvents() {
        controlPanelView.getNewPuzzleBtn().setOnAction(e -> generateNewPuzzle());
        controlPanelView.getHintBtn().setOnAction(e -> requestAiHint());
        controlPanelView.getSolveBtn().setOnAction(e -> solveCurrentBoard());
        controlPanelView.getUndoBtn().setOnAction(e -> handleUndo());
        controlPanelView.getRedoBtn().setOnAction(e -> handleRedo());
        controlPanelView.getClearBtn().setOnAction(e -> handleClearInput());

        for (int i = 0; i < 9; i++) {
            int digit = i + 1;
            controlPanelView.getDigitButtons()[i].setOnAction(e -> handleDigitInput(digit));
        }
    }

    private void generateNewPuzzle() {
        if (generator == null) {
            this.generator = new PuzzleGenerator();
        }
        Difficulty difficulty = controlPanelView.getDifficultyCombo().getValue();
        setControlsBusy(true, "Generating " + difficulty + " puzzle...");

        Task<Board> task = new Task<>() {
            @Override
            protected Board call() {
                return generator.generatePuzzle(difficulty);
            }
        };

        task.setOnSucceeded(e -> {
            currentBoard = task.getValue();
            boardView.clearHint();
            boardView.selectCell(0, 0);
            refreshBoard();
            setControlsBusy(false, "New " + difficulty + " puzzle ready.");
        });

        task.setOnFailed(e -> {
            setControlsBusy(false, "Failed to generate puzzle.");
        });

        Thread worker = new Thread(task, "sudoku-generator");
        worker.setDaemon(true);
        worker.start();
    }

    private void requestAiHint() {
        if (currentBoard == null || hintEngine == null) {
            return;
        }
        Board snapshot = currentBoard.copy();
        setControlsBusy(true, "Computing DL4J hint...");

        Task<Optional<HintEngine.Hint>> task = new Task<>() {
            @Override
            protected Optional<HintEngine.Hint> call() {
                return hintEngine.suggestHint(snapshot);
            }
        };

        task.setOnSucceeded(e -> {
            Optional<HintEngine.Hint> hintOpt = task.getValue();
            if (hintOpt.isPresent()) {
                HintEngine.Hint hint = hintOpt.get();
                boardView.highlightHint(hint.row(), hint.col());
                boardView.selectCell(hint.row(), hint.col());
                refreshBoard();
                statusLabel.setText(String.format(
                        "Hint: place %d at R%dC%d (confidence %.1f%%)",
                        hint.digit(),
                        hint.row() + 1,
                        hint.col() + 1,
                        hint.confidence() * 100.0
                ));
            } else {
                statusLabel.setText("No valid hint available for current board state.");
            }
            setControlsBusy(false, statusLabel.getText());
        });

        task.setOnFailed(e -> setControlsBusy(false, "Error computing AI hint."));

        Thread worker = new Thread(task, "dl4j-hint");
        worker.setDaemon(true);
        worker.start();
    }

    private void solveCurrentBoard() {
        if (currentBoard == null) {
            return;
        }
        if (solver == null) {
            this.solver = new BacktrackingSolver();
        }
        Board snapshot = currentBoard.copy();
        setControlsBusy(true, "Solving with MRV backtracking...");

        Task<Optional<Board>> task = new Task<>() {
            @Override
            protected Optional<Board> call() {
                return solver.solve(snapshot);
            }
        };

        task.setOnSucceeded(e -> {
            Optional<Board> solvedOpt = task.getValue();
            if (solvedOpt.isPresent()) {
                Board solved = solvedOpt.get();
                for (int r = 0; r < Board.SIZE; r++) {
                    for (int c = 0; c < Board.SIZE; c++) {
                        Cell cell = currentBoard.getCell(r, c);
                        if (!cell.isFixed()) {
                            currentBoard.applyMove(r, c, solved.getValue(r, c), Set.of());
                        }
                    }
                }
                boardView.clearHint();
                refreshBoard();
                setControlsBusy(false, "Puzzle solved!");
            } else {
                setControlsBusy(false, "Current board has no valid solution.");
            }
        });

        task.setOnFailed(e -> setControlsBusy(false, "Solver encountered an error."));

        Thread worker = new Thread(task, "sudoku-solver");
        worker.setDaemon(true);
        worker.start();
    }

    private void handleDigitInput(int digit) {
        if (currentBoard == null) {
            return;
        }
        int r = boardView.getSelectedRow();
        int c = boardView.getSelectedCol();
        Cell cell = currentBoard.getCell(r, c);
        if (cell.isFixed()) {
            statusLabel.setText("Fixed clue cell cannot be edited.");
            return;
        }

        if (controlPanelView.getNotesToggle().isSelected()) {
            Set<Integer> updatedNotes = new LinkedHashSet<>(cell.getNotes());
            if (!updatedNotes.add(digit)) {
                updatedNotes.remove(digit);
            }
            currentBoard.applyMove(r, c, 0, updatedNotes);
        } else {
            int nextValue = (cell.getValue() == digit) ? 0 : digit;
            currentBoard.applyMove(r, c, nextValue, Set.of());
        }

        boardView.clearHint();
        refreshBoard();
        if (currentBoard.isCompleteAndValid()) {
            statusLabel.setText("Congratulations! Sudoku completed validly.");
        }
    }

    private void handleClearInput() {
        if (currentBoard == null) {
            return;
        }
        int r = boardView.getSelectedRow();
        int c = boardView.getSelectedCol();
        if (!currentBoard.getCell(r, c).isFixed()) {
            currentBoard.applyMove(r, c, 0, Set.of());
            boardView.clearHint();
            refreshBoard();
        }
    }

    private void handleUndo() {
        if (currentBoard != null && currentBoard.canUndo()) {
            currentBoard.undo();
            boardView.clearHint();
            refreshBoard();
        }
    }

    private void handleRedo() {
        if (currentBoard != null && currentBoard.canRedo()) {
            currentBoard.redo();
            boardView.clearHint();
            refreshBoard();
        }
    }

    private void refreshBoard() {
        if (currentBoard != null) {
            boardView.render(currentBoard);
            controlPanelView.getUndoBtn().setDisable(!currentBoard.canUndo());
            controlPanelView.getRedoBtn().setDisable(!currentBoard.canRedo());
        }
    }

    private void setControlsBusy(boolean busy, String message) {
        controlPanelView.getNewPuzzleBtn().setDisable(busy);
        controlPanelView.getHintBtn().setDisable(busy);
        controlPanelView.getSolveBtn().setDisable(busy);
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }
}