package org.example.a4;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.geometry.Point2D;

/**
 * Draws the entire scene (Stars, Groups, Handles) every time the model changes.
 */
public class StarView extends Canvas {
    private StarModel model;
    private InteractionModel iModel;
    private StarController controller;

    public StarView(StarModel model, InteractionModel iModel) {
        super(1500, 900);
        this.model = model;
        this.iModel = iModel;
        // Allows canvas to receive keyboard events
        this.setFocusTraversable(true);
    }

    public void setController(StarController controller) {
        this.controller = controller;
        // Hook up mouse and key events
        this.setOnMousePressed(e -> {
            this.requestFocus();
            controller.handlePressed(e);
        });
        this.setOnMouseDragged(controller::handleDragged);
        this.setOnMouseReleased(controller::handleReleased);
        this.setOnKeyPressed(controller::handleKeyPressed);
    }

    public void setupSubscription(PSManager manager) {
        manager.subscribe(PSManager.MODEL_CHANGED, this::draw);
        manager.subscribe(PSManager.SELECTION_CHANGED, this::draw);
    }

    /**
     * Main rendering loop. Clears screen and redraws all items.
     */
    public void draw() {
        GraphicsContext gc = getGraphicsContext2D();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, getWidth(), getHeight());

        for (Groupable item : model.getItems()) {
            boolean selected = iModel.isSelected(item);
            item.draw(gc, selected);

            if (selected) {
                drawHandles(gc, item);
            }
        }
    }

    /**
     * Draws the Resize (Bottom-Right) and Rotate (Top) handles for selected items.
     * Uses dashed red lines to visually connect handles to the item.
     */
    private void drawHandles(GraphicsContext gc, Groupable item) {
        Affine t = new Affine();
        t.appendTranslation(item.getX(), item.getY());
        t.appendRotation(item.getRotation());
        t.appendScale(item.getScaleX(), item.getScaleY());

        double[] b;
        if (item instanceof Star) {
            double r = Star.INITIAL_RADIUS;
            b = new double[]{-r, -r, r, r};
        } else {
            b = ((StarGroup)item).getLocalBounds();
        }

        double minX = b[0];
        double minY = b[1];
        double maxX = b[2];
        double maxY = b[3];

        // Calculate handle positions
        double midX = (minX + maxX) / 2.0;
        double midY = (minY + maxY) / 2.0;

        Point2D pBottomCenter = t.transform(midX, maxY);
        Point2D pRightCenter  = t.transform(maxX, midY);
        Point2D pCorner       = t.transform(maxX, maxY); // Resize Handle

        // Draw Tangential Connector Lines
        gc.save();
        gc.setStroke(Color.RED);
        gc.setLineWidth(2);
        gc.setLineDashes(5);

        gc.beginPath();
        gc.moveTo(pBottomCenter.getX(), pBottomCenter.getY());
        gc.lineTo(pCorner.getX(), pCorner.getY());
        gc.lineTo(pRightCenter.getX(), pRightCenter.getY());
        gc.stroke();

        // Rotate Handle Connector
        Point2D rotatePos = t.transform(midX, minY - 20/item.getScaleY());
        Point2D topEdge   = t.transform(midX, minY);

        gc.strokeLine(topEdge.getX(), topEdge.getY(), rotatePos.getX(), rotatePos.getY());

        gc.restore();

        // Draw Handle Dots
        gc.setFill(Color.CHOCOLATE);
        gc.fillOval(pCorner.getX() - 5, pCorner.getY() - 5, 10, 10);
        gc.fillOval(rotatePos.getX() - 5, rotatePos.getY() - 5, 10, 10);
    }
}