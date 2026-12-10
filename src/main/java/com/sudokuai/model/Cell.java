package com.sudokuai.model;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

public class Cell {
    private final int row;
    private final int col;
    private int value; // 0 means empty, 1-9 means filled
    private final boolean fixed; // true for initial puzzle clues
    private final Set<Integer> notes = new TreeSet<>();

    public Cell(int row, int col, int value, boolean fixed) {
        this.row = row;
        this.col = col;
        this.value = value;
        this.fixed = fixed;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getBoxIndex() {
        return (row / 3) * 3 + (col / 3);
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        if (fixed) {
            throw new IllegalStateException("Cannot modify a fixed clue cell at (" + row + ", " + col + ")");
        }
        this.value = value;
        if (value != 0) {
            this.notes.clear();
        }
    }

    public boolean isFixed() {
        return fixed;
    }

    public boolean isEmpty() {
        return value == 0;
    }

    public Set<Integer> getNotes() {
        return Collections.unmodifiableSet(notes);
    }

    public void toggleNote(int candidate) {
        if (fixed || value != 0 || candidate < 1 || candidate > 9) {
            return;
        }
        if (!notes.add(candidate)) {
            notes.remove(candidate);
        }
    }

    public void clearNotes() {
        notes.clear();
    }

    public Cell copy() {
        Cell clone = new Cell(row, col, value, fixed);
        clone.notes.addAll(this.notes);
        return clone;
    }
}