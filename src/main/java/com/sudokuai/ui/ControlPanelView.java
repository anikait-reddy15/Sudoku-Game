package com.sudokuai.ui;

import com.sudokuai.model.Difficulty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ControlPanelView extends VBox {
    private final ComboBox<Difficulty> difficultyCombo = new ComboBox<>();
    private final Button newPuzzleBtn = new Button("New Puzzle");
    private final Button hintBtn = new Button("AI Hint");
    private final Button solveBtn = new Button("Solve");
    private final Button undoBtn = new Button("Undo");
    private final Button redoBtn = new Button("Redo");
    private final Button clearBtn = new Button("Clear");
    private final ToggleButton notesToggle = new ToggleButton("Notes Mode: OFF");
    private final Button[] digitButtons = new Button[9];

    public ControlPanelView() {
        setSpacing(12);
        setPadding(new Insets(12));
        setPrefWidth(250);
        getStyleClass().add("control-panel");

        Label title = new Label("Controls");
        title.getStyleClass().add("panel-title");

        difficultyCombo.getItems().addAll(Difficulty.values());
        difficultyCombo.setValue(Difficulty.MEDIUM);
        difficultyCombo.setMaxWidth(Double.MAX_VALUE);

        newPuzzleBtn.setMaxWidth(Double.MAX_VALUE);
        hintBtn.setMaxWidth(Double.MAX_VALUE);
        solveBtn.setMaxWidth(Double.MAX_VALUE);
        notesToggle.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setMaxWidth(Double.MAX_VALUE);

        notesToggle.selectedProperty().addListener((obs, oldVal, isSelected) ->
                notesToggle.setText(isSelected ? "Notes Mode: ON" : "Notes Mode: OFF")
        );

        HBox historyRow = new HBox(8, undoBtn, redoBtn);
        historyRow.setAlignment(Pos.CENTER);
        undoBtn.setMaxWidth(Double.MAX_VALUE);
        redoBtn.setMaxWidth(Double.MAX_VALUE);

        GridPane keypad = new GridPane();
        keypad.setHgap(6);
        keypad.setVgap(6);
        keypad.setAlignment(Pos.CENTER);

        for (int i = 0; i < 9; i++) {
            int digit = i + 1;
            Button btn = new Button(Integer.toString(digit));
            btn.setPrefSize(56, 44);
            btn.getStyleClass().add("digit-button");
            digitButtons[i] = btn;
            keypad.add(btn, i % 3, i / 3);
        }

        getChildren().addAll(
                title,
                new Label("Difficulty"),
                difficultyCombo,
                newPuzzleBtn,
                hintBtn,
                solveBtn,
                notesToggle,
                historyRow,
                clearBtn,
                keypad
        );
    }

    public ComboBox<Difficulty> getDifficultyCombo() {
        return difficultyCombo;
    }

    public Button getNewPuzzleBtn() {
        return newPuzzleBtn;
    }

    public Button getHintBtn() {
        return hintBtn;
    }

    public Button getSolveBtn() {
        return solveBtn;
    }

    public Button getUndoBtn() {
        return undoBtn;
    }

    public Button getRedoBtn() {
        return redoBtn;
    }

    public Button getClearBtn() {
        return clearBtn;
    }

    public ToggleButton getNotesToggle() {
        return notesToggle;
    }

    public Button[] getDigitButtons() {
        return digitButtons;
    }
}