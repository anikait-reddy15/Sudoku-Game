package com.sudokuai.solver;

import com.sudokuai.model.Board;
import com.sudokuai.model.Cell;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BacktrackingSolver implements SudokuSolver {

    @Override
    public Optional<Board> solve(Board board) {
        return solveWithSteps(board, null);
    }

    @Override
    public Optional<Board> solveWithSteps(Board board, List<SolverStep> stepsOut) {
        if (board == null || !hasValidExistingBoard(board)) {
            return Optional.empty();
        }

        Board working = board.copy();
        boolean solved = backtrack(working, 0, stepsOut);
        if (!solved) {
            return Optional.empty();
        }
        if (stepsOut != null) {
            stepsOut.add(new SolverStep(-1, -1, 0, SolverStep.StepType.SOLVED, 0));
        }
        return Optional.of(working);
    }

    private boolean backtrack(Board board, int depth, List<SolverStep> stepsOut) {
        Cell target = selectMostConstrainedCell(board);
        if (target == null) {
            return true; // No empty cells remain
        }

        int row = target.getRow();
        int col = target.getCol();
        List<Integer> candidates = getValidCandidates(board, row, col);

        for (int candidate : candidates) {
            board.getCell(row, col).setValue(candidate);
            if (stepsOut != null) {
                stepsOut.add(new SolverStep(row, col, candidate, SolverStep.StepType.TRY, depth));
            }

            if (backtrack(board, depth + 1, stepsOut)) {
                return true;
            }

            board.getCell(row, col).setValue(0);
            if (stepsOut != null) {
                stepsOut.add(new SolverStep(row, col, 0, SolverStep.StepType.BACKTRACK, depth));
            }
        }

        return false;
    }

    private Cell selectMostConstrainedCell(Board board) {
        Cell bestCell = null;
        int minOptions = Integer.MAX_VALUE;

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Cell cell = board.getCell(r, c);
                if (cell.isEmpty()) {
                    int count = countValidCandidates(board, r, c);
                    if (count == 0) {
                        return cell; // Immediate dead end
                    }
                    if (count < minOptions) {
                        minOptions = count;
                        bestCell = cell;
                        if (minOptions == 1) {
                            return bestCell;
                        }
                    }
                }
            }
        }
        return bestCell;
    }

    private int countValidCandidates(Board board, int row, int col) {
        int count = 0;
        for (int num = 1; num <= 9; num++) {
            if (board.isValidPlacement(row, col, num)) {
                count++;
            }
        }
        return count;
    }

    private List<Integer> getValidCandidates(Board board, int row, int col) {
        List<Integer> valid = new ArrayList<>(9);
        for (int num = 1; num <= 9; num++) {
            if (board.isValidPlacement(row, col, num)) {
                valid.add(num);
            }
        }
        return valid;
    }

    private boolean hasValidExistingBoard(Board board) {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int val = board.getValue(r, c);
                if (val != 0 && !board.isValidPlacement(r, c, val)) {
                    return false;
                }
            }
        }
        return true;
    }
}