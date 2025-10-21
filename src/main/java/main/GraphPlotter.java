package main;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class GraphPlotter extends Pane {
    private final Canvas canvas;
    private double minX, maxX;
    private boolean hasGraph = false;
    private String message = null;

    private final double scalePxPerUnit = 40.0;

    public GraphPlotter() {
        canvas = new Canvas(900, 600);
        getChildren().add(canvas);

        widthProperty().addListener(e -> resizeCanvas());
        heightProperty().addListener(e -> resizeCanvas());
    }

    private void resizeCanvas() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        redraw();
    }

    public void showMessage(String msg) {
        this.message = msg;
        this.hasGraph = false;
        redraw();
    }

    public void updateRange(double minX, double maxX) {
        this.minX = minX;
        this.maxX = maxX;
        this.hasGraph = true;
        this.message = null;
        redraw();
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();
        double h = canvas.getHeight();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, w, h);

        double centerX = w / 2;
        double centerY = h / 2;

        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(1);
        for (double x = centerX % scalePxPerUnit; x < w; x += scalePxPerUnit)
            gc.strokeLine(x, 0, x, h);
        for (double y = centerY % scalePxPerUnit; y < h; y += scalePxPerUnit)
            gc.strokeLine(0, y, w, y);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeLine(0, centerY, w, centerY);
        gc.strokeLine(centerX, 0, centerX, h);

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(12));

        for (double x = centerX; x < w; x += scalePxPerUnit) {
            int val = (int) Math.round((x - centerX) / scalePxPerUnit);
            if (val != 0) gc.fillText(String.valueOf(val), x + 2, centerY - 2);
        }
        for (double x = centerX; x > 0; x -= scalePxPerUnit) {
            int val = (int) Math.round((x - centerX) / scalePxPerUnit);
            if (val != 0) gc.fillText(String.valueOf(val), x + 2, centerY - 2);
        }
        for (double y = centerY; y < h; y += scalePxPerUnit) {
            int val = (int) Math.round((centerY - y) / scalePxPerUnit);
            if (val != 0) gc.fillText(String.valueOf(val), centerX + 4, y - 2);
        }
        for (double y = centerY; y > 0; y -= scalePxPerUnit) {
            int val = (int) Math.round((centerY - y) / scalePxPerUnit);
            if (val != 0) gc.fillText(String.valueOf(val), centerX + 4, y - 2);
        }

        if (message != null) {
            gc.setFill(Color.RED);
            gc.setFont(Font.font("Arial", 18));
            gc.fillText(message, 30, 40);
            return;
        }

        if (hasGraph) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(2);

            double step = 0.01;

            Double prevSx = null, prevSy = null;
            for (double x = minX; x <= maxX; x += step) {
                if (Math.abs(x + 1.0) < 1e-6) {
                    prevSx = null;
                    prevSy = null;
                    continue;
                }

                double y = Math.cos(x * x) / (x + 1.0);
                double sx = centerX + x * scalePxPerUnit;
                double sy = centerY - y * scalePxPerUnit;

                if (sx >= 0 && sx <= w && sy >= 0 && sy <= h) {
                    if (prevSx != null && prevSy != null)
                        gc.strokeLine(prevSx, prevSy, sx, sy);
                }

                prevSx = sx;
                prevSy = sy;
            }
        }
    }
}
