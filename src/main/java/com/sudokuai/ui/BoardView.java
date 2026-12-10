package com.sudokuai.ui;

import com.sudokuai.model.Board;
import com.sudokuai.model.Cell;
import java.util.Set;
import java.util.function.BiConsumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

public class BoardView extends GridPane {
    private final StackPane[][] cellPanes = new StackPane[Board.SIZE][Board.SIZE];
    private final Label[][] valueLabels = new Label[Board.SIZE][Board.SIZE];
    private final Label[][] noteLabels = new Label[Board.SIZE][Board.SIZE];

    private int selectedRow = 0;
    private int selectedCol = 0;
    private int hintedRow = -1;
    private int hintedCol = -1;
    private BiConsumer<Integer, Integer> onCellSelected;

    public BoardView() {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(12));
        getStyleClass().add("sudoku-board");
        buildGrid();
    }

    public void setOnCellSelected(BiConsumer<Integer, Integer> onCellSelected) {
        this.onCellSelected = onCellSelected;
    }

    public int getSelectedRow() {
        return selectedRow;
    }

    public int getSelectedCol() {
        return selectedCol;
    }

    public void selectCell(int row, int col) {
        if (row >= 0 && row < Board.SIZE && col >= 0 && col < Board.SIZE) {
            this.selectedRow = row;
            this.selectedCol = col;
            if (onCellSelected != null) {
                onCellSelected.accept(row, col);
            }
        }
    }

    public void highlightHint(int row, int col) {
        this.hintedRow = row;
        this.hintedCol = col;
    }

    public void clearHint() {
        this.hintedRow = -1;
        this.hintedCol = -1;
    }

    private void buildGrid() {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                StackPane cellPane = new StackPane();
                cellPane.setPrefSize(58, 58);
                cellPane.setMinSize(46, 46);
                cellPane.getStyleClass().add("sudoku-cell");

                int topW = (r % 3 == 0) ? 3 : 1;
                int rightW = (c == Board.SIZE - 1) ? 3 : ((c % 3 == 2) ? 3 : 1);
                int bottomW = (r == Board.SIZE - 1) ? 3 : ((r % 3 == 2) ? 3 : 1);
                int leftW = (c % 3 == 0) ? 3 : 1;

                cellPane.setStyle(String.format(
                        "-fx-border-color: #334155; -fx-border-width: %d %d %d %d;",
                        topW, rightW, bottomW, leftW
                ));

                Label valLabel = new Label();
                valLabel.getStyleClass().add("cell-value");

                Label notesLabel = new Label();
                notesLabel.getStyleClass().add("cell-notes");
                notesLabel.setWrapText(true);
                notesLabel.setAlignment(Pos.TOP_LEFT);
                StackPane.setAlignment(notesLabel, Pos.TOP_LEFT);
                StackPane.setMargin(notesLabel, new Insets(3));

                cellPane.getChildren().addAll(notesLabel, valLabel);

                final int row = r;
                final int col = c;
                cellPane.setOnMouseClicked(event -> selectCell(row, col));

                cellPanes[r][c] = cellPane;
                valueLabels[r][c] = valLabel;
                noteLabels[r][c] = notesLabel;
                add(cellPane, c, r);
            }
        }
    }

    public void render(Board board) {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Cell cell = board.getCell(r, c);
                StackPane pane = cellPanes[r][c];
                Label valLabel = valueLabels[r][c];
                Label notesLabel = noteLabels[r][c];

                pane.getStyleClass().removeAll(
                        "cell-selected",
                        "cell-peer",
                        "cell-fixed",
                        "cell-user",
                        "cell-conflict",
                        "cell-hint"
                );
                valLabel.getStyleClass().removeAll("value-fixed", "value-user", "value-conflict");

                if (r == selectedRow && c == selectedCol) {
                    pane.getStyleClass().add("cell-selected");
                } else if (r == selectedRow || c == selectedCol
                        || (r / 3 == selectedRow / 3 && c / 3 == selectedCol / 3)) {
                    pane.getStyleClass().add("cell-peer");
                }

                if (r == hintedRow && c == hintedCol) {
                    pane.getStyleClass().add("cell-hint");
                }

                int val = cell.getValue();
                if (val != 0) {
                    valLabel.setText(Integer.toString(val));
                    notesLabel.setText("");
                    if (cell.isFixed()) {
                        pane.getStyleClass().add("cell-fixed");
                        valLabel.getStyleClass().add("value-fixed");
                    } else {
                        pane.getStyleClass().add("cell-user");
                        valLabel.getStyleClass().add("value-user");
                    }
                    if (!board.isValidPlacement(r, c, val)) {
                        pane.getStyleClass().add("cell-conflict");
                        valLabel.getStyleClass().add("value-conflict");
                    }
                } else {
                    valLabel.setText("");
                    Set<Integer> notes = cell.getNotes();
                    notesLabel.setText(formatNotes(notes));
                }
            }
        }
    }

    private String formatNotes(Set<Integer> notes) {
        if (notes.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int n : notes) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(n);
        }
        return sb.toString();
    }
}