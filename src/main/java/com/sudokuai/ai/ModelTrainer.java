package com.sudokuai.ai;

import com.sudokuai.generator.PuzzleGenerator;
import com.sudokuai.model.Board;
import com.sudokuai.model.Difficulty;
import com.sudokuai.solver.BacktrackingSolver;
import com.sudokuai.solver.SudokuSolver;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.deeplearning4j.nn.api.OptimizationAlgorithm;
import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.dataset.DataSet;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.learning.config.Adam;
import org.nd4j.linalg.lossfunctions.LossFunctions;

public class ModelTrainer {
    private final FeatureEncoder encoder;
    private final PuzzleGenerator generator;
    private final SudokuSolver solver;
    private final Random random;

    public ModelTrainer() {
        this(new FeatureEncoder(), new PuzzleGenerator(), new BacktrackingSolver(), new Random(42L));
    }

    public ModelTrainer(
            FeatureEncoder encoder,
            PuzzleGenerator generator,
            SudokuSolver solver,
            Random random
    ) {
        this.encoder = encoder;
        this.generator = generator;
        this.solver = solver;
        this.random = random;
    }

    public MultiLayerNetwork buildNetwork() {
        MultiLayerConfiguration conf = new NeuralNetConfiguration.Builder()
                .seed(42L)
                .optimizationAlgo(OptimizationAlgorithm.STOCHASTIC_GRADIENT_DESCENT)
                .weightInit(WeightInit.XAVIER)
                .updater(new Adam(1e-3))
                .list()
                .layer(new DenseLayer.Builder()
                        .nIn(FeatureEncoder.INPUT_FEATURES)
                        .nOut(256)
                        .activation(Activation.RELU)
                        .build())
                .layer(new DenseLayer.Builder()
                        .nIn(256)
                        .nOut(256)
                        .activation(Activation.RELU)
                        .build())
                .layer(new OutputLayer.Builder(LossFunctions.LossFunction.MCXENT)
                        .nIn(256)
                        .nOut(FeatureEncoder.OUTPUT_CLASSES)
                        .activation(Activation.SOFTMAX)
                        .build())
                .build();

        MultiLayerNetwork net = new MultiLayerNetwork(conf);
        net.init();
        return net;
    }

    public MultiLayerNetwork trainModel(int puzzleCount, int epochs) {
        List<Board> states = new ArrayList<>();
        List<int[]> targets = new ArrayList<>(); // {row, col, digit}
        Difficulty[] levels = Difficulty.values();

        for (int i = 0; i < puzzleCount; i++) {
            Difficulty diff = levels[i % levels.length];
            Board puzzle = generator.generatePuzzle(diff);
            Optional<Board> solvedOpt = solver.solve(puzzle);
            if (solvedOpt.isEmpty()) {
                continue;
            }
            Board solved = solvedOpt.get();

            List<int[]> emptyCells = new ArrayList<>();
            for (int r = 0; r < Board.SIZE; r++) {
                for (int c = 0; c < Board.SIZE; c++) {
                    if (puzzle.getCell(r, c).isEmpty()) {
                        emptyCells.add(new int[]{r, c});
                    }
                }
            }
            Collections.shuffle(emptyCells, random);

            // Sample up to 6 intermediate states per puzzle
            int samples = Math.min(6, emptyCells.size());
            Board current = puzzle.copy();
            for (int s = 0; s < samples; s++) {
                int[] targetCell = emptyCells.get(s);
                int tr = targetCell[0];
                int tc = targetCell[1];
                int digit = solved.getValue(tr, tc);

                states.add(current.copy());
                targets.add(new int[]{tr, tc, digit});
                current.getCell(tr, tc).setValue(digit);
            }
        }

        MultiLayerNetwork net = buildNetwork();
        if (states.isEmpty()) {
            return net;
        }

        int n = states.size();
        INDArray inputBatch = Nd4j.zeros(n, FeatureEncoder.INPUT_FEATURES);
        INDArray labelBatch = Nd4j.zeros(n, FeatureEncoder.OUTPUT_CLASSES);

        for (int i = 0; i < n; i++) {
            INDArray x = encoder.encodeBoard(states.get(i));
            int[] t = targets.get(i);
            INDArray y = encoder.encodeTargetLabel(t[0], t[1], t[2]);
            inputBatch.putRow(i, x.getRow(0));
            labelBatch.putRow(i, y.getRow(0));
        }

        DataSet dataSet = new DataSet(inputBatch, labelBatch);
        for (int epoch = 0; epoch < epochs; epoch++) {
            dataSet.shuffle(random.nextLong());
            net.fit(dataSet);
        }
        return net;
    }

    public void saveModel(MultiLayerNetwork network, File destination) throws IOException {
        File parent = destination.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        network.save(destination, true);
    }
}