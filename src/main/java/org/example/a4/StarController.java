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

        ArrayList<Groupable> items = (ArrayList<Groupable>) model.getItems();
        Groupable hitItem = null;
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).contains(x, y)) {
                hitItem = items.get(i);
                break;
            }
        }

        if (hitItem != null) {
            if (e.isControlDown()) {
                if (iModel.isSelected(hitItem)) {
                    iModel.removeFromSelection(hitItem);
                } else {
                    iModel.addToSelection(hitItem);
                }
            } else {
                if (!iModel.isSelected(hitItem)) {
                    iModel.setSelected(hitItem);
                }
            }
            state = State.DRAGGING_MOVE;
            currentItem = hitItem;
        } else {
            if (!e.isControlDown()) {
                iModel.clearSelection();
            }

            state = State.DRAGGING_CREATE;
            Star newStar = new Star(x, y, 0.1);
            model.addItem(newStar);
            if (e.isControlDown()) {
                iModel.addToSelection(newStar);
            } else {
                iModel.setSelected(newStar);
            }
            currentItem = newStar;
        }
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

        if (e.getCode() == KeyCode.G) {
            if (iModel.getSelection().size() > 1) {
                // FIX 1: Rotation Pivot - Calculate Geometric Center
                List<Groupable> selected = new ArrayList<>(iModel.getSelection());

                double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
                double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;

                for (Groupable item : selected) {
                    double[] b = item.getBounds(); // World/Parent Bounds
                    if (b[0] < minX) minX = b[0];
                    if (b[1] < minY) minY = b[1];
                    if (b[2] > maxX) maxX = b[2];
                    if (b[3] > maxY) maxY = b[3];
                }

                double centerX = (minX + maxX) / 2.0;
                double centerY = (minY + maxY) / 2.0;

                StarGroup group = new StarGroup();
                group.setX(centerX);
                group.setY(centerY);

                for (Groupable item : selected) {
                    model.removeItem(item);
                    // Reparenting: Shift coordinates to be relative to Group Center
                    item.setX(item.getX() - centerX);
                    item.setY(item.getY() - centerY);
                    group.addChild(item);
                }

                model.addItem(group);
                iModel.setSelected(group);
            }
        }

        if (e.getCode() == KeyCode.U) {
            StarGroup targetGroup = null;
            for (Groupable item : iModel.getSelection()) {
                if (item instanceof StarGroup) {
                    targetGroup = (StarGroup) item;
                    break;
                }
            }

            if (targetGroup != null) {
                Affine groupT = new Affine();
                groupT.appendTranslation(targetGroup.getX(), targetGroup.getY());
                groupT.appendRotation(targetGroup.getRotation());
                // FIX 2: Ungrouping with non-uniform scale
                groupT.appendScale(targetGroup.getScaleX(), targetGroup.getScaleY());

                for (Groupable child : targetGroup.getChildren()) {
                    Point2D childPos = groupT.transform(child.getX(), child.getY());
                    child.setX(childPos.getX());
                    child.setY(childPos.getY());
                    child.rotate(targetGroup.getRotation());
                    // Multiply scales
                    child.setScaleX(child.getScaleX() * targetGroup.getScaleX());
                    child.setScaleY(child.getScaleY() * targetGroup.getScaleY());

                    model.addItem(child);
                    iModel.addToSelection(child);
                }

                model.removeItem(targetGroup);
                iModel.removeFromSelection(targetGroup);
            }
        }
    }

    // --- Helpers ---

    private void performAnchoredResize(Groupable s, double mx, double my) {
        // FIX 2: Freeform Resizing Logic
        // 1. Get Transform without scale
        Affine tPosRot = new Affine();
        tPosRot.appendTranslation(s.getX(), s.getY());
        tPosRot.appendRotation(s.getRotation());

        // 2. Identify Local Bounds (unscaled)
        double[] b;
        if (s instanceof Star) {
            double r = Star.INITIAL_RADIUS;
            b = new double[]{-r, -r, r, r};
        } else {
            b = ((StarGroup)s).getLocalBounds();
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