package com.sudokuai.ai;

import com.sudokuai.model.Board;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;

public class FeatureEncoder {
    public static final int NUM_CELLS = Board.SIZE * Board.SIZE; // 81
    public static final int NUM_STATES = 10; // 0 (empty) + 1..9
    public static final int INPUT_FEATURES = NUM_CELLS * NUM_STATES; // 810
    public static final int NUM_DIGITS = 9;
    public static final int OUTPUT_CLASSES = NUM_CELLS * NUM_DIGITS; // 729

    public INDArray encodeBoard(Board board) {
        INDArray features = Nd4j.zeros(1, INPUT_FEATURES);
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int val = board.getValue(r, c);
                if (val < 0 || val > 9) {
                    val = 0;
                }
                int cellIdx = r * Board.SIZE + c;
                int colIdx = cellIdx * NUM_STATES + val;
                features.putScalar(0, colIdx, 1.0);
            }
        }
        return features;
    }

    public INDArray encodeTargetLabel(int row, int col, int digit) {
        validateMove(row, col, digit);
        INDArray label = Nd4j.zeros(1, OUTPUT_CLASSES);
        label.putScalar(0, toActionIndex(row, col, digit), 1.0);
        return label;
    }

    public int toActionIndex(int row, int col, int digit) {
        validateMove(row, col, digit);
        int cellIdx = row * Board.SIZE + col;
        return cellIdx * NUM_DIGITS + (digit - 1);
    }

    public int decodeRow(int actionIndex) {
        return (actionIndex / NUM_DIGITS) / Board.SIZE;
    }

    public int decodeCol(int actionIndex) {
        return (actionIndex / NUM_DIGITS) % Board.SIZE;
    }

    public int decodeDigit(int actionIndex) {
        return (actionIndex % NUM_DIGITS) + 1;
    }

    private void validateMove(int row, int col, int digit) {
        if (row < 0 || row >= Board.SIZE || col < 0 || col >= Board.SIZE || digit < 1 || digit > 9) {
            throw new IllegalArgumentException(
                    "Invalid move coordinates/digit: row=" + row + ", col=" + col + ", digit=" + digit
            );
        }
    }
}