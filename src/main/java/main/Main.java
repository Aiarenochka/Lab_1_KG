package main;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class Main extends Application {
    private GraphPlotter plotter;

    @Override
    public void start(Stage stage) {
        TextField minXField = new TextField();
        TextField maxXField = new TextField();
        minXField.setPromptText("0");
        maxXField.setPromptText("0");

        Button buildButton = new Button("Побудувати");
        buildButton.setStyle(
                "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;"
        );

        Label functionLabel = new Label("Функція: y = cos(x²) / (x + 1)");
        functionLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #1E3A8A; -fx-font-weight: bold;");

        HBox controls = new HBox(15,
                functionLabel,
                new Label("Мін X:"), minXField,
                new Label("Макс X:"), maxXField,
                buildButton
        );
        controls.setPadding(new Insets(10));
        controls.setStyle("-fx-background-color: #f2f2f2; -fx-border-color: #ccc;");

        plotter = new GraphPlotter();

        buildButton.setOnAction(e -> {
            try {
                double minX = Double.parseDouble(minXField.getText().trim());
                double maxX = Double.parseDouble(maxXField.getText().trim());
                if (minX < maxX) {
                    plotter.updateRange(minX, maxX);
                } else {
                    plotter.showMessage("Помилка: min має бути менше max.");
                }
            } catch (NumberFormatException ex) {
                plotter.showMessage("Помилка: введіть числа.");
            }
        });

        BorderPane root = new BorderPane();
        root.setTop(controls);
        root.setCenter(plotter);

        Scene scene = new Scene(root, 950, 700);
        stage.setTitle("Побудова графіка");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
