package com.sudokuai.ai;

import com.sudokuai.model.Board;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.nd4j.linalg.api.ndarray.INDArray;

public class SudokuHintModel {
    public static final String DEFAULT_CLASSPATH_MODEL = "/models/sudoku-hint-model.zip";

    private final MultiLayerNetwork network;
    private final FeatureEncoder encoder;

    public SudokuHintModel(MultiLayerNetwork network, FeatureEncoder encoder) {
        this.network = network;
        this.encoder = encoder;
    }

    public static SudokuHintModel loadOrTrainDefault(File externalModelFile, FeatureEncoder encoder) {
        try {
            if (externalModelFile != null && externalModelFile.exists() && externalModelFile.length() > 0) {
                MultiLayerNetwork loaded = MultiLayerNetwork.load(externalModelFile, true);
                return new SudokuHintModel(loaded, encoder);
            }

            try (InputStream in = SudokuHintModel.class.getResourceAsStream(DEFAULT_CLASSPATH_MODEL)) {
                if (in != null) {
                    Path temp = Files.createTempFile("sudoku-hint-model-", ".zip");
                    temp.toFile().deleteOnExit();
                    Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
                    MultiLayerNetwork loaded = MultiLayerNetwork.load(temp.toFile(), true);
                    return new SudokuHintModel(loaded, encoder);
                }
            }
        } catch (IOException | RuntimeException ignored) {
            // Fall through to quick on-demand training when no valid serialized ZIP exists yet
        }

        ModelTrainer trainer = new ModelTrainer(
                encoder,
                new com.sudokuai.generator.PuzzleGenerator(),
                new com.sudokuai.solver.BacktrackingSolver(),
                new java.util.Random(42L)
        );
        MultiLayerNetwork trained = trainer.trainModel(40, 8);
        return new SudokuHintModel(trained, encoder);
    }

    public INDArray predictProbabilities(Board board) {
        INDArray input = encoder.encodeBoard(board);
        return network.output(input, false);
    }
}