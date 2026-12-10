package com.sudokuai.model;

import java.util.Set;
import java.util.TreeSet;

public record Move(
        int row,
        int col,
        int previousValue,
        int newValue,
        Set<Integer> previousNotes,
        Set<Integer> newNotes
) {
    public Move {
        previousNotes = Set.copyOf(new TreeSet<>(previousNotes));
        newNotes = Set.copyOf(new TreeSet<>(newNotes));
    }
}