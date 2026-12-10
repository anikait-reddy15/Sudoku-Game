package com.sudokuai.ai;

import java.io.File;
import java.io.IOException;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;

public class TrainModelMain {
    public static void main(String[] args) throws IOException {
        int puzzleCount = (args.length > 0) ? Integer.parseInt(args[0]) : 250;
        int epochs = (args.length > 1) ? Integer.parseInt(args[1]) : 20;

        File outputFile = new File("src/main/resources/models/sudoku-hint-model.zip");
        ModelTrainer trainer = new ModelTrainer();

        System.out.println("Training DL4J Sudoku hint model on " + puzzleCount + " puzzles for " + epochs + " epochs...");
        MultiLayerNetwork network = trainer.trainModel(puzzleCount, epochs);
        trainer.saveModel(network, outputFile);
        System.out.println("Saved trained model to: " + outputFile.getAbsolutePath());
    }
}