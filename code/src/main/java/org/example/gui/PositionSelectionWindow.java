package org.example.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.paint.Color;
import org.example.util.Localization;
import static java.lang.Math.clamp;

public class PositionSelectionWindow {
    private final Stage stage = new Stage(StageStyle.UTILITY);
    private final Rectangle marker = new Rectangle(80, 50, Color.TRANSPARENT);

    private double offsetX;
    private double offsetY;

    public record Result(double xFactor, double yFactor) {}

    public PositionSelectionWindow() {
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setAlwaysOnTop(true);

        Pane canvas = new Pane();
        canvas.setPrefSize(480, 270);
        canvas.setStyle("-fx-border-color: gray;");

        marker.setStroke(Color.DODGERBLUE);
        marker.setStrokeWidth(2);
        marker.relocate(200, 110);
        canvas.getChildren().add(marker);

        marker.setOnMousePressed(e -> {
            offsetX = e.getSceneX() - marker.getLayoutX();
            offsetY = e.getSceneY() - marker.getLayoutY();
        });

        marker.setOnMouseDragged(e -> {
            double x = e.getSceneX() - offsetX;
            double y = e.getSceneY() - offsetY;
            x = clamp(x, 0, canvas.getWidth() - marker.getWidth());
            y = clamp(y, 0, canvas.getHeight() - marker.getHeight());
            marker.relocate(x, y);
        });

        Button saveButton = new Button(Localization.get("ui.windows.position_selection.button1"));
        saveButton.setOnAction(_ -> stage.close());

        VBox root = new VBox(10, canvas, saveButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(10));
        stage.setScene(new Scene(root));
    }

    public Result showAndWait() {
        stage.showAndWait();
        double fx = marker.getLayoutX() / stage.getScene().getWidth();
        double fy = marker.getLayoutY() / stage.getScene().getHeight();
        return new Result(fx, fy);
    }
}
