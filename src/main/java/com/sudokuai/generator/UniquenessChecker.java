package com.sudokuai.generator;

import com.sudokuai.model.Board;
import com.sudokuai.model.Cell;

public class UniquenessChecker {

    public int countSolutions(Board board, int limit) {
        if (board == null || limit <= 0 || !hasValidExistingBoard(board)) {
            return 0;
        }
        Board working = board.copy();
        return searchSolutions(working, limit, 0);
    }

    public boolean hasUniqueSolution(Board board) {
        return countSolutions(board, 2) == 1;
    }

    private int searchSolutions(Board board, int limit, int foundSoFar) {
        if (foundSoFar >= limit) {
            return foundSoFar;
        }

        Cell target = selectMostConstrainedCell(board);
        if (target == null) {
            return foundSoFar + 1;
        }

        int row = target.getRow();
        int col = target.getCol();
        int count = foundSoFar;

        for (int num = 1; num <= Board.SIZE; num++) {
            if (board.isValidPlacement(row, col, num)) {
                board.getCell(row, col).setValue(num);
                count = searchSolutions(board, limit, count);
                board.getCell(row, col).setValue(0);
                if (count >= limit) {
                    return count;
                }
            }
        }

        return count;
    }

    private Cell selectMostConstrainedCell(Board board) {
        Cell best = null;
        int minCandidates = Integer.MAX_VALUE;

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Cell cell = board.getCell(r, c);
                if (cell.isEmpty()) {
                    int candidates = countValidCandidates(board, r, c);
                    if (candidates == 0) {
                        return cell;
                    }
                    if (candidates < minCandidates) {
                        minCandidates = candidates;
                        best = cell;
                        if (minCandidates == 1) {
                            return best;
                        }
                    }
                }
            }
        }
        return best;
    }

    private int countValidCandidates(Board board, int row, int col) {
        int count = 0;
        for (int num = 1; num <= Board.SIZE; num++) {
            if (board.isValidPlacement(row, col, num)) {
                count++;
            }
        }
        return count;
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