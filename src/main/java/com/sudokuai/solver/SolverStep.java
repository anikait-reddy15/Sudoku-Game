package com.sudokuai.solver;

public record SolverStep(
        int row,
        int col,
        int value,
        StepType type,
        int depth
) {
    public enum StepType {
        TRY,
        BACKTRACK,
        SOLVED
    }
}