package com.sudokuai.generator;

import com.sudokuai.model.Board;
import com.sudokuai.model.Difficulty;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class PuzzleGenerator {
    private final UniquenessChecker uniquenessChecker;
    private final Random random;

    public PuzzleGenerator() {
        this(new UniquenessChecker(), new Random());
    }

    public PuzzleGenerator(UniquenessChecker uniquenessChecker, Random random) {
        this.uniquenessChecker = uniquenessChecker;
        this.random = random;
    }

    public Board generatePuzzle(Difficulty difficulty) {
        int[][] solvedGrid = generateSolvedGrid();
        int targetClues = difficulty.getMinClues()
                + random.nextInt(difficulty.getMaxClues() - difficulty.getMinClues() + 1);
        int targetRemovals = (Board.SIZE * Board.SIZE) - targetClues;

        List<int[]> positions = new ArrayList<>(Board.SIZE * Board.SIZE);
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                positions.add(new int[]{r, c});
            }
        }
        Collections.shuffle(positions, random);

        int removed = 0;
        for (int[] pos : positions) {
            if (removed >= targetRemovals) {
                break;
            }
            int r = pos[0];
            int c = pos[1];
            int backup = solvedGrid[r][c];
            solvedGrid[r][c] = 0;

            Board candidateBoard = new Board(solvedGrid);
            if (uniquenessChecker.hasUniqueSolution(candidateBoard)) {
                removed++;
            } else {
                solvedGrid[r][c] = backup;
            }
        }

        return new Board(solvedGrid);
    }

    public int[][] generateSolvedGrid() {
        int[][] grid = new int[Board.SIZE][Board.SIZE];
        fillDiagonalBoxes(grid);
        fillRemaining(grid, 0, 0);
        return grid;
    }

    private void fillDiagonalBoxes(int[][] grid) {
        for (int box = 0; box < Board.SIZE; box += Board.BOX_SIZE) {
            List<Integer> nums = shuffledDigits();
            int idx = 0;
            for (int r = 0; r < Board.BOX_SIZE; r++) {
                for (int c = 0; c < Board.BOX_SIZE; c++) {
                    grid[box + r][box + c] = nums.get(idx++);
                }
            }
        }
    }

    private boolean fillRemaining(int[][] grid, int row, int col) {
        if (row == Board.SIZE) {
            return true;
        }
        int nextRow = (col == Board.SIZE - 1) ? row + 1 : row;
        int nextCol = (col == Board.SIZE - 1) ? 0 : col + 1;

        if (grid[row][col] != 0) {
            return fillRemaining(grid, nextRow, nextCol);
        }

        List<Integer> candidates = shuffledDigits();
        for (int num : candidates) {
            if (isSafe(grid, row, col, num)) {
                grid[row][col] = num;
                if (fillRemaining(grid, nextRow, nextCol)) {
                    return true;
                }
                grid[row][col] = 0;
            }
        }
        return false;
    }

    private List<Integer> shuffledDigits() {
        List<Integer> nums = new ArrayList<>(Board.SIZE);
        for (int i = 1; i <= Board.SIZE; i++) {
            nums.add(i);
        }
        Collections.shuffle(nums, random);
        return nums;
    }

    private boolean isSafe(int[][] grid, int row, int col, int num) {
        for (int i = 0; i < Board.SIZE; i++) {
            if (grid[row][i] == num || grid[i][col] == num) {
                return false;
            }
        }
        int boxStartRow = (row / Board.BOX_SIZE) * Board.BOX_SIZE;
        int boxStartCol = (col / Board.BOX_SIZE) * Board.BOX_SIZE;
        for (int r = boxStartRow; r < boxStartRow + Board.BOX_SIZE; r++) {
            for (int c = boxStartCol; c < boxStartCol + Board.BOX_SIZE; c++) {
                if (grid[r][c] == num) {
                    return false;
                }
            }
        }
        return true;
    }
}