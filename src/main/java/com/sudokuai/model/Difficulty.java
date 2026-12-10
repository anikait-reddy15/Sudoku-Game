package com.sudokuai.model;

public enum Difficulty {
    EASY(36, 45),
    MEDIUM(30, 35),
    HARD(25, 29),
    EXPERT(20, 24);

    private final int minClues;
    private final int maxClues;

    Difficulty(int minClues, int maxClues) {
        this.minClues = minClues;
        this.maxClues = maxClues;
    }

    public int getMinClues() {
        return minClues;
    }

    public int getMaxClues() {
        return maxClues;
    }
}