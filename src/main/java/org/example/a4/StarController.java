package org.example.a4;

import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.transform.Affine;

import java.util.ArrayList;

public class StarController {
    private StarModel model;
    private InteractionModel iModel;

    private enum State {
        READY, DRAGGING_CREATE, DRAGGING_MOVE, DRAGGING_RESIZE, DRAGGING_ROTATE
    }
    private State state = State.READY;

    private double prevX, prevY;
    private double startX, startY;
    private Star currentStar;

    public StarController(StarModel model, InteractionModel iModel) {
        this.model = model;
        this.iModel = iModel;
    }

    public void handlePressed(MouseEvent e) {
        double x = e.getX();
        double y = e.getY();
        prevX = x;
        prevY = y;
        startX = x;
        startY = y;

        // Clear selection on right-click
        if (e.getButton() == MouseButton.SECONDARY) {
            iModel.clearSelection();
            return;
        }

        // Check handles first
        for (Star s : iModel.getSelection()) {
            if (checkResizeHandle(s, x, y)) {
                state = State.DRAGGING_RESIZE;
                currentStar = s;
                return;
            }
            if (checkRotateHandle(s, x, y)) {
                state = State.DRAGGING_ROTATE;
                currentStar = s;
                return;
            }
        }

        ArrayList<Star> stars = (ArrayList<Star>) model.getStars();
        for (int i = stars.size() - 1; i >= 0; i--) {
            Star s = stars.get(i);
            if (s.contains(x, y)) {
                iModel.setSelected(s);
                state = State.DRAGGING_MOVE;
                currentStar = s;
                return;
            }
        }

        // Create new star
        iModel.clearSelection();
        state = State.DRAGGING_CREATE;
        currentStar = new Star(x, y, 0.1); // Start small
        model.addStar(currentStar);
        iModel.setSelected(currentStar);
    }

    public void handleDragged(MouseEvent e) {
        double x = e.getX();
        double y = e.getY();
        double dx = x - prevX;
        double dy = y - prevY;

        switch (state) {
            case DRAGGING_CREATE:
                double width = x - startX;
                double height = y - startY;

                if (width > 0 && height > 0) {
                    double newScale = Math.max(width, height) / 200.0;
                    currentStar.setScale(newScale);
                    // center moves as we drag out the box
                    currentStar.setX(startX + width/2);
                    currentStar.setY(startY + height/2);
                    model.notifyChange();
                }
                break;

            case DRAGGING_MOVE:
                if (currentStar != null) {
                    currentStar.setX(currentStar.getX() + dx);
                    currentStar.setY(currentStar.getY() + dy);
                    model.notifyChange();
                }
                break;

            case DRAGGING_RESIZE:
                // Resize relative to Top-Left
                if (currentStar != null) {
                    performAnchoredResize(currentStar, x, y);
                    model.notifyChange();
                }
                break;

            case DRAGGING_ROTATE:
                if (currentStar != null) {
                    double angleDelta = dx; // 1 pixel = 1 degree
                    currentStar.setRotation(currentStar.getRotation() + angleDelta);
                    model.notifyChange();
                }
                break;
        }

        prevX = x;
        prevY = y;
    }


    private void performAnchoredResize(Star s, double mx, double my) {
        double r = Star.INITIAL_RADIUS;

        Affine t = new Affine();
        t.appendTranslation(s.getX(), s.getY());
        t.appendRotation(s.getRotation());
        t.appendScale(s.getScale(), s.getScale());

        Point2D anchorWorld = t.transform(-r, -r);


        double vx = mx - anchorWorld.getX();
        double vy = my - anchorWorld.getY();
        double currentDragDist = Math.sqrt(vx*vx + vy*vy);

        double baseDiagonal = (2 * r) * Math.sqrt(2);

        double newScale = currentDragDist / baseDiagonal;

        if (newScale < 0.1) newScale = 0.1;

        s.setScale(newScale);

        double rads = Math.toRadians(s.getRotation());
        double rx = -r * newScale;
        double ry = -r * newScale;

        double rotatedRX = rx * Math.cos(rads) - ry * Math.sin(rads);
        double rotatedRY = rx * Math.sin(rads) + ry * Math.cos(rads);

        s.setX(anchorWorld.getX() - rotatedRX);
        s.setY(anchorWorld.getY() - rotatedRY);
    }

    public void handleReleased(MouseEvent e) {
        state = State.READY;
    }

    public void handleKeyPressed(KeyEvent e) {
        if (e.getCode() == KeyCode.DELETE || e.getCode() == KeyCode.BACK_SPACE) {
            ArrayList<Star> toDelete = new ArrayList<>(iModel.getSelection());
            if (!toDelete.isEmpty()) {
                for (Star s : toDelete) {
                    model.removeStar(s);
                }
                iModel.clearSelection();
            }
        }
    }

    // Helper methods

    private boolean checkResizeHandle(Star s, double mx, double my) {
        Affine t = new Affine();
        t.appendTranslation(s.getX(), s.getY());
        t.appendRotation(s.getRotation());
        t.appendScale(s.getScale(), s.getScale());

        double r = Star.INITIAL_RADIUS;
        Point2D p = t.transform(r, r);

        return new Point2D(mx, my).distance(p) <= 10;
    }

    private boolean checkRotateHandle(Star s, double mx, double my) {
        Affine t = new Affine();
        t.appendTranslation(s.getX(), s.getY());
        t.appendRotation(s.getRotation());
        t.appendScale(s.getScale(), s.getScale());

        double r = Star.INITIAL_RADIUS;
        Point2D p = t.transform(0, -r - 20/s.getScale());

        return new Point2D(mx, my).distance(p) <= 10;
    }
}