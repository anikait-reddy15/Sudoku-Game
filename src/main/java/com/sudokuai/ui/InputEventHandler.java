package com.sudokuai.ui;

import com.sudokuai.model.Board;
import java.util.function.Consumer;
import javafx.scene.input.KeyEvent;

public class InputEventHandler {
    private final BoardView boardView;
    private final Consumer<Integer> onDigitInput;
    private final Runnable onClearInput;
    private final Runnable onUndo;
    private final Runnable onRedo;
    private final Runnable onToggleNotes;

    public InputEventHandler(
            BoardView boardView,
            Consumer<Integer> onDigitInput,
            Runnable onClearInput,
            Runnable onUndo,
            Runnable onRedo,
            Runnable onToggleNotes
    ) {
        this.boardView = boardView;
        this.onDigitInput = onDigitInput;
        this.onClearInput = onClearInput;
        this.onUndo = onUndo;
        this.onRedo = onRedo;
        this.onToggleNotes = onToggleNotes;
    }

    public void handleKeyPressed(KeyEvent event) {
        int r = boardView.getSelectedRow();
        int c = boardView.getSelectedCol();

        switch (event.getCode()) {
            case UP, W -> {
                boardView.selectCell((r + Board.SIZE - 1) % Board.SIZE, c);
                event.consume();
            }
            case DOWN, S -> {
                boardView.selectCell((r + 1) % Board.SIZE, c);
                event.consume();
            }
            case LEFT, A -> {
                boardView.selectCell(r, (c + Board.SIZE - 1) % Board.SIZE);
                event.consume();
            }
            case RIGHT, D -> {
                boardView.selectCell(r, (c + 1) % Board.SIZE);
                event.consume();
            }
            case DIGIT1, NUMPAD1 -> triggerDigit(1, event);
            case DIGIT2, NUMPAD2 -> triggerDigit(2, event);
            case DIGIT3, NUMPAD3 -> triggerDigit(3, event);
            case DIGIT4, NUMPAD4 -> triggerDigit(4, event);
            case DIGIT5, NUMPAD5 -> triggerDigit(5, event);
            case DIGIT6, NUMPAD6 -> triggerDigit(6, event);
            case DIGIT7, NUMPAD7 -> triggerDigit(7, event);
            case DIGIT8, NUMPAD8 -> triggerDigit(8, event);
            case DIGIT9, NUMPAD9 -> triggerDigit(9, event);
            case BACK_SPACE, DELETE, DIGIT0, NUMPAD0 -> {
                onClearInput.run();
                event.consume();
            }
            case Z -> {
                onUndo.run();
                event.consume();
            }
            case Y -> {
                onRedo.run();
                event.consume();
            }
            case N -> {
                onToggleNotes.run();
                event.consume();
            }
            default -> {
            }
        }
    }

    private void triggerDigit(int digit, KeyEvent event) {
        onDigitInput.accept(digit);
        event.consume();
    }
}