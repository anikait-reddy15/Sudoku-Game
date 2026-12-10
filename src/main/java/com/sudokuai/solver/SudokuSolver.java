package com.sudokuai.solver;

import com.sudokuai.model.Board;
import java.util.List;
import java.util.Optional;

public interface SudokuSolver {
    Optional<Board> solve(Board board);

    Optional<Board> solveWithSteps(Board board, List<SolverStep> stepsOut);
}