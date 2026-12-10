module com.sudokuai {
    requires javafx.controls;
    requires javafx.fxml;
    requires deeplearning4j.core;
    requires transitive deeplearning4j.nn;
    requires transitive nd4j.api;

    opens com.sudokuai to javafx.fxml;
    opens com.sudokuai.ui to javafx.fxml;

    exports com.sudokuai;
    exports com.sudokuai.model;
    exports com.sudokuai.solver;
    exports com.sudokuai.generator;
    exports com.sudokuai.ai;
    exports com.sudokuai.ui;
}