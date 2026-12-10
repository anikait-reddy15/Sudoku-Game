package com.sudokuai.ai;

import com.sudokuai.model.Board;
import com.sudokuai.model.Cell;
import com.sudokuai.solver.BacktrackingSolver;
import com.sudokuai.solver.SudokuSolver;
import java.util.Optional;
import org.nd4j.linalg.api.ndarray.INDArray;

public class HintEngine {
    private final SudokuHintModel model;
    private final FeatureEncoder encoder;
    private final SudokuSolver solver;

    public record Hint(int row, int col, int digit, double confidence, String reason) {
    }

    public HintEngine(SudokuHintModel model, FeatureEncoder encoder) {
        this(model, encoder, new BacktrackingSolver());
    }

    public HintEngine(SudokuHintModel model, FeatureEncoder encoder, SudokuSolver solver) {
        this.model = model;
        this.encoder = encoder;
        this.solver = solver;
    }

    public Optional<Hint> suggestHint(Board board) {
        if (board == null) {
            return Optional.empty();
        }

        Optional<Board> solvedOpt = solver.solve(board);
        if (solvedOpt.isEmpty()) {
            return Optional.empty();
        }
        Board solved = solvedOpt.get();

        INDArray probs = model.predictProbabilities(board);
        int bestRow = -1;
        int bestCol = -1;
        int bestDigit = -1;
        double bestScore = -1.0;

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Cell cell = board.getCell(r, c);
                if (!cell.isEmpty()) {
                    continue;
                }
                int expectedDigit = solved.getValue(r, c);
                if (board.isValidPlacement(r, c, expectedDigit)) {
                    int actionIdx = encoder.toActionIndex(r, c, expectedDigit);
                    double score = probs.getDouble(0, actionIdx);
                    if (score > bestScore) {
                        bestScore = score;
                        bestRow = r;
                        bestCol = c;
                        bestDigit = expectedDigit;
                    }
                }
            }
        }

        if (bestRow != -1) {
            return Optional.of(new Hint(
                    bestRow,
                    bestCol,
                    bestDigit,
                    Math.max(0.0, Math.min(1.0, bestScore)),
                    "DL4J ranked move verified against valid solution"
            ));
        }

        // Fallback to first empty cell's solved digit
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                if (board.getCell(r, c).isEmpty()) {
                    int digit = solved.getValue(r, c);
                    return Optional.of(new Hint(r, c, digit, 0.0, "Fallback solver hint"));
                }
            }
        }

        return Optional.empty();
    }
}