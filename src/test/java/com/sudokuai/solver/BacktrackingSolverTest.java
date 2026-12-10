package com.sudokuai.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sudokuai.model.Board;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BacktrackingSolverTest {
    private static final int[][] VALID_PUZZLE = {
        {5, 3, 0, 0, 7, 0, 0, 0, 0},
        {6, 0, 0, 1, 9, 5, 0, 0, 0},
        {0, 9, 8, 0, 0, 0, 0, 6, 0},
        {8, 0, 0, 0, 6, 0, 0, 0, 3},
        {4, 0, 0, 8, 0, 3, 0, 0, 1},
        {7, 0, 0, 0, 2, 0, 0, 0, 6},
        {0, 6, 0, 0, 0, 0, 2, 8, 0},
        {0, 0, 0, 4, 1, 9, 0, 0, 5},
        {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    private static final int[][] CONFLICTING_PUZZLE = {
        {5, 5, 0, 0, 7, 0, 0, 0, 0},
        {6, 0, 0, 1, 9, 5, 0, 0, 0},
        {0, 9, 8, 0, 0, 0, 0, 6, 0},
        {8, 0, 0, 0, 6, 0, 0, 0, 3},
        {4, 0, 0, 8, 0, 3, 0, 0, 1},
        {7, 0, 0, 0, 2, 0, 0, 0, 6},
        {0, 6, 0, 0, 0, 0, 2, 8, 0},
        {0, 0, 0, 4, 1, 9, 0, 0, 5},
        {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    @Test
    void solvesValidPuzzleCompletelyAndPreservesFixedClues() {
        Board board = new Board(VALID_PUZZLE);
        Optional<Board> solved = new BacktrackingSolver().solve(board);

        assertTrue(solved.isPresent());
        assertTrue(solved.get().isCompleteAndValid());
        assertEquals(5, solved.get().getValue(0, 0));
        assertEquals(3, solved.get().getValue(0, 1));
        assertEquals(7, solved.get().getValue(0, 4));
    }

    @Test
    void returnsEmptyForConflictingBoard() {
        Board board = new Board(CONFLICTING_PUZZLE);

        assertTrue(new BacktrackingSolver().solve(board).isEmpty());
        assertFalse(board.isCompleteAndValid());
    }

    @Test
    void recordsStepsWhenRequested() {
        Board board = new Board(VALID_PUZZLE);
        List<SolverStep> steps = new ArrayList<>();

        Optional<Board> solved =
                new BacktrackingSolver().solveWithSteps(board, steps);

        assertTrue(solved.isPresent());
        assertFalse(steps.isEmpty());
        assertEquals(SolverStep.StepType.SOLVED,
                steps.get(steps.size() - 1).type());
    }
}