package com.sudokuai.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sudokuai.model.Board;
import org.junit.jupiter.api.Test;
import org.nd4j.linalg.api.ndarray.INDArray;

class FeatureEncoderTest {
    @Test
    void encodesBoardAndTargetActionRoundTrip() {
        FeatureEncoder encoder = new FeatureEncoder();
        Board board = new Board();
        board.getCell(0, 0).setValue(5);

        INDArray features = encoder.encodeBoard(board);
        assertEquals(1, features.rows());
        assertEquals(FeatureEncoder.INPUT_FEATURES, features.columns());
        assertEquals(1.0, features.getDouble(0, 5), 1e-6);
        assertEquals(1.0, features.getDouble(0, 10), 1e-6);

        int actionIndex = encoder.toActionIndex(2, 4, 9);
        assertEquals(2, encoder.decodeRow(actionIndex));
        assertEquals(4, encoder.decodeCol(actionIndex));
        assertEquals(9, encoder.decodeDigit(actionIndex));

        INDArray label = encoder.encodeTargetLabel(2, 4, 9);
        assertEquals(1.0, label.getDouble(0, actionIndex), 1e-6);
    }

    @Test
    void rejectsOutOfRangeDigit() {
        FeatureEncoder encoder = new FeatureEncoder();
        assertThrows(IllegalArgumentException.class,
                () -> encoder.encodeTargetLabel(0, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> encoder.encodeTargetLabel(0, 0, 10));
    }
}