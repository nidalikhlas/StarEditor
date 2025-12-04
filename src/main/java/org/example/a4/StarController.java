package org.example.a4;

import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.transform.Affine;

import java.util.ArrayList;
import java.util.List;

public class StarController {
    private StarModel model;
    private InteractionModel iModel;

    private enum State {
        READY, DRAGGING_CREATE, DRAGGING_MOVE, DRAGGING_RESIZE, DRAGGING_ROTATE
    }
    private State state = State.READY;

    private double prevX, prevY;
    private double startX, startY;
    private Groupable currentItem;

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

        if (e.getButton() == MouseButton.SECONDARY) {
            iModel.clearSelection();
            return;
        }

        for (Groupable item : iModel.getSelection()) {
            if (checkResizeHandle(item, x, y)) {
                state = State.DRAGGING_RESIZE;
                currentItem = item;
                return;
            }
            if (checkRotateHandle(item, x, y)) {
                state = State.DRAGGING_ROTATE;
                currentItem = item;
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
                if (currentItem instanceof Star) {
                    double width = x - startX;
                    double height = y - startY;
                    if (width > 0 && height > 0) {
                        // FIX 2: Create with non-uniform scale logic
                        double newScaleX = width / (Star.INITIAL_RADIUS * 2);
                        double newScaleY = height / (Star.INITIAL_RADIUS * 2);
                        // Start small logic handled by setScale check internally?
                        // Or just set directly.
                        currentItem.setScaleX(newScaleX);
                        currentItem.setScaleY(newScaleY);
                        currentItem.setX(startX + width/2);
                        currentItem.setY(startY + height/2);
                        model.notifyChange();
                    }
                }
                break;

            case DRAGGING_MOVE:
                for (Groupable item : iModel.getSelection()) {
                    item.move(dx, dy);
                }
                model.notifyChange();
                break;

            case DRAGGING_RESIZE:
                if (currentItem != null) {
                    // FIX 2: Resize ONLY the item whose handle was grabbed
                    // and allow freeform distortion
                    performAnchoredResize(currentItem, x, y);
                    model.notifyChange();
                }
                break;

            case DRAGGING_ROTATE:
                double angleDelta = dx;
                for (Groupable item : iModel.getSelection()) {
                    item.rotate(angleDelta);
                }
                model.notifyChange();
                break;
        }

        prevX = x;
        prevY = y;
    }

    public void handleReleased(MouseEvent e) {
        state = State.READY;
    }

    public void handleKeyPressed(KeyEvent e) {
        if (e.getCode() == KeyCode.DELETE || e.getCode() == KeyCode.BACK_SPACE) {
            List<Groupable> toDelete = new ArrayList<>(iModel.getSelection());
            if (!toDelete.isEmpty()) {
                for (Groupable item : toDelete) {
                    model.removeItem(item);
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

        // 3. World Anchor (Top-Left)
        Point2D anchorWorld = tPosRot.transform(b[0] * s.getScaleX(), b[1] * s.getScaleY());

        // 4. Calculate Drag Vector (Mouse - Anchor)
        double dx = mx - anchorWorld.getX();
        double dy = my - anchorWorld.getY();

        // 5. Project Drag Vector onto Local Axes (rotated)
        double rads = Math.toRadians(s.getRotation());
        double cos = Math.cos(rads);
        double sin = Math.sin(rads);

        // Local X axis unit vector in world space: (cos, sin)
        // Local Y axis unit vector in world space: (-sin, cos)

        double newWidthProjected = dx * cos + dy * sin;
        double newHeightProjected = dx * (-sin) + dy * cos;

        // 6. Base dimensions (unscaled)
        double baseW = b[2] - b[0];
        double baseH = b[3] - b[1];
        if (baseW < 1) baseW = 1;
        if (baseH < 1) baseH = 1;

        // 7. Calculate New Scales
        double newScaleX = newWidthProjected / baseW;
        double newScaleY = newHeightProjected / baseH;

        // Constraint: Min Size
        if (newScaleX < 0.1) newScaleX = 0.1;
        if (newScaleY < 0.1) newScaleY = 0.1;

        s.setScaleX(newScaleX);
        s.setScaleY(newScaleY);

        // 8. Update Center Position to keep Anchor fixed
        // New Center = AnchorWorld - Rotate(LocalAnchor * NewScale)
        // LocalAnchor is (b[0], b[1])

        double localAnchorScaledX = b[0] * newScaleX;
        double localAnchorScaledY = b[1] * newScaleY;

        // Rotate back to world space relative to center
        double rotX = localAnchorScaledX * cos - localAnchorScaledY * sin;
        double rotY = localAnchorScaledX * sin + localAnchorScaledY * cos;

        s.setX(anchorWorld.getX() - rotX);
        s.setY(anchorWorld.getY() - rotY);
    }

    private boolean checkResizeHandle(Groupable s, double mx, double my) {
        Affine t = new Affine();
        t.appendTranslation(s.getX(), s.getY());
        t.appendRotation(s.getRotation());
        t.appendScale(s.getScaleX(), s.getScaleY());

        double[] b;
        if (s instanceof Star) {
            double r = Star.INITIAL_RADIUS;
            b = new double[]{-r, -r, r, r};
        } else {
            b = ((StarGroup)s).getLocalBounds();
        }

        // Handle is at MaxX, MaxY
        Point2D p = t.transform(b[2], b[3]);
        return new Point2D(mx, my).distance(p) <= 10;
    }

    private boolean checkRotateHandle(Groupable s, double mx, double my) {
        Affine t = new Affine();
        t.appendTranslation(s.getX(), s.getY());
        t.appendRotation(s.getRotation());
        t.appendScale(s.getScaleX(), s.getScaleY());

        double[] b;
        if (s instanceof Star) {
            double r = Star.INITIAL_RADIUS;
            b = new double[]{-r, -r, r, r};
        } else {
            b = ((StarGroup)s).getLocalBounds();
        }

        double midX = (b[0] + b[2]) / 2.0;
        // Use ScaleY for offset
        Point2D p = t.transform(midX, b[1] - 20/s.getScaleY());
        return new Point2D(mx, my).distance(p) <= 10;
    }
}