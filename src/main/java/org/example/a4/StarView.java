package org.example.a4;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.geometry.Point2D;

public class StarView extends Canvas {
    private StarModel model;
    private InteractionModel iModel;
    private StarController controller;

    public StarView(StarModel model, InteractionModel iModel) {
        super(1500, 900);
        this.model = model;
        this.iModel = iModel;
        this.setFocusTraversable(true);
    }

    public void setController(StarController controller) {
        this.controller = controller;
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

    public void draw() {
        GraphicsContext gc = getGraphicsContext2D();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, getWidth(), getHeight());

        for (Star star : model.getStars()) {
            boolean selected = iModel.isSelected(star);
            star.draw(gc, selected);

            if (selected) {
                drawHandles(gc, star);
            }
        }
    }

    private void drawHandles(GraphicsContext gc, Star star) {
        double r = star.getCanonicalRadius();

        Affine t = new Affine();
        t.appendTranslation(star.getX(), star.getY());
        t.appendRotation(star.getRotation());
        t.appendScale(star.getScale(), star.getScale());

        Point2D pBottom = t.transform(0, r);  // Point on oval (bottom)
        Point2D pRight  = t.transform(r, 0);  // Point on oval (right)
        Point2D pHandle = t.transform(r, r);  // The Handle center

        gc.save();
        gc.setStroke(Color.RED);
        gc.setLineDashes(5);
        gc.setLineWidth(2);

        gc.beginPath();
        gc.moveTo(pBottom.getX(), pBottom.getY());
        gc.lineTo(pHandle.getX(), pHandle.getY());
        gc.lineTo(pRight.getX(), pRight.getY());
        gc.stroke();
        gc.restore();

        Point2D rotatePos = t.transform(0, -r - 20/star.getScale());
        Point2D topOfStar = t.transform(0, -r);

        gc.save();
        gc.setStroke(Color.RED);
        gc.setLineWidth(2);
        gc.setLineDashes(5);
        gc.strokeLine(topOfStar.getX(), topOfStar.getY(), rotatePos.getX(), rotatePos.getY());
        gc.restore();


        // Resize Handle (Bottom Right)
        gc.setFill(Color.CHOCOLATE);
        gc.fillOval(pHandle.getX() - 5, pHandle.getY() - 5, 10, 10);

        // Rotate Handle Circle (Top)
        gc.fillOval(rotatePos.getX() - 5, rotatePos.getY() - 5, 10, 10);
    }
}