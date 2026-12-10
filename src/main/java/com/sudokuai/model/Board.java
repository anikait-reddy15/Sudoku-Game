package com.sudokuai.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;

public class Board {
    public static final int SIZE = 9;
    public static final int BOX_SIZE = 3;

    private final Cell[][] grid = new Cell[SIZE][SIZE];
    private final Deque<Move> undoStack = new ArrayDeque<>();
    private final Deque<Move> redoStack = new ArrayDeque<>();

    public Board() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                grid[r][c] = new Cell(r, c, 0, false);
            }
        }
    }

    public Board(int[][] initialValues) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                int val = initialValues[r][c];
                grid[r][c] = new Cell(r, c, val, val != 0);
            }
        }
    }

    public Cell getCell(int row, int col) {
        validateCoords(row, col);
        return grid[row][col];
    }

    public int getValue(int row, int col) {
        return getCell(row, col).getValue();
    }

    public boolean isValidPlacement(int row, int col, int num) {
        validateCoords(row, col);
        if (num < 1 || num > 9) {
            return false;
        }

        // Check row and column
        for (int i = 0; i < SIZE; i++) {
            if (i != col && grid[row][i].getValue() == num) {
                return false;
            }
            if (i != row && grid[i][col].getValue() == num) {
                return false;
            }
        }

        // Check 3x3 subgrid
        int startRow = (row / BOX_SIZE) * BOX_SIZE;
        int startCol = (col / BOX_SIZE) * BOX_SIZE;
        for (int r = startRow; r < startRow + BOX_SIZE; r++) {
            for (int c = startCol; c < startCol + BOX_SIZE; c++) {
                if ((r != row || c != col) && grid[r][c].getValue() == num) {
                    return false;
                }
            }
        }
        return true;
    }

    public void applyMove(int row, int col, int newValue, Set<Integer> newNotes) {
        Cell cell = getCell(row, col);
        if (cell.isFixed()) {
            return;
        }
        int prevValue = cell.getValue();
        Set<Integer> prevNotes = cell.getNotes();

        cell.setValue(newValue);
        cell.clearNotes();
        if (newValue == 0 && newNotes != null) {
            for (int n : newNotes) {
                cell.toggleNote(n);
            }
        }

        undoStack.push(new Move(row, col, prevValue, cell.getValue(), prevNotes, cell.getNotes()));
        redoStack.clear();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public Move undo() {
        if (!canUndo()) {
            return null;
        }
        Move move = undoStack.pop();
        Cell cell = grid[move.row()][move.col()];
        restoreState(cell, move.previousValue(), move.previousNotes());
        redoStack.push(move);
        return move;
    }

    public Move redo() {
        if (!canRedo()) {
            return null;
        }
        Move move = redoStack.pop();
        Cell cell = grid[move.row()][move.col()];
        restoreState(cell, move.newValue(), move.newNotes());
        undoStack.push(move);
        return move;
    }

    private void restoreState(Cell cell, int value, Set<Integer> notes) {
        // Temporarily reset via reflection-free helper by recreating cell state if needed
        grid[cell.getRow()][cell.getCol()] = new Cell(cell.getRow(), cell.getCol(), value, cell.isFixed());
        if (value == 0) {
            for (int n : notes) {
                grid[cell.getRow()][cell.getCol()].toggleNote(n);
            }
        }
    }

    public boolean isCompleteAndValid() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                int val = grid[r][c].getValue();
                if (val == 0 || !isValidPlacement(r, c, val)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Board copy() {
        Board copy = new Board();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                copy.grid[r][c] = this.grid[r][c].copy();
            }
        }
        copy.undoStack.addAll(this.undoStack);
        copy.redoStack.addAll(this.redoStack);
        return copy;
    }

    public int[][] toIntArray() {
        int[][] arr = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                arr[r][c] = grid[r][c].getValue();
            }
        }
        return arr;
    }

    private void validateCoords(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IndexOutOfBoundsException("Coordinates out of 9x9 bounds: (" + row + ", " + col + ")");
        }
    }
}