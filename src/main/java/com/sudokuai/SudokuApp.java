package com.sudokuai;

import com.sudokuai.ai.FeatureEncoder;
import com.sudokuai.ai.HintEngine;
import com.sudokuai.ai.SudokuHintModel;
import com.sudokuai.generator.PuzzleGenerator;
import com.sudokuai.solver.BacktrackingSolver;
import com.sudokuai.ui.MainController;
import java.io.File;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SudokuApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlUrl = getClass().getResource("/fxml/main-view.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException("Missing /fxml/main-view.fxml on classpath");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        MainController controller = loader.getController();
        FeatureEncoder encoder = new FeatureEncoder();
        SudokuHintModel hintModel = SudokuHintModel.loadOrTrainDefault(
                new File("src/main/resources/models/sudoku-hint-model.zip"),
                encoder
        );

        controller.initializeServices(
                new PuzzleGenerator(),
                new BacktrackingSolver(),
                new HintEngine(hintModel, encoder)
        );

        Scene scene = new Scene(root, 860, 660);
        URL cssUrl = getClass().getResource("/css/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Sudoku AI - JavaFX & DeepLearning4J");
        primaryStage.setMinWidth(760);
        primaryStage.setMinHeight(580);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}