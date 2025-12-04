package org.example.a4;

import org.example.a4.Command.*;
import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.transform.Affine;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller handles all user input (Mouse, Keyboard).
 * Implements a State Machine for drag interactions.
 * Generates Commands for the undo stack upon action completion.
 */
public class StarController {
    private StarModel model;
    private InteractionModel iModel;

    private enum State {
        READY, DRAGGING_CREATE, DRAGGING_MOVE, DRAGGING_RESIZE, DRAGGING_ROTATE
    }
    private State state = State.READY;

    // Drag tracking variables
    private double prevX, prevY;
    private double startX, startY;
    private Groupable currentItem;

    private double totalDx, totalDy;
    private double totalRotation;
    // Snapshot for resize undo
    private double oldX, oldY, oldSX, oldSY;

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

        totalDx = 0;
        totalDy = 0;
        totalRotation = 0;

        // Right-click deselects
        if (e.getButton() == MouseButton.SECONDARY) {
            iModel.clearSelection();
            return;
        }

        for (Groupable item : iModel.getSelection()) {
            if (checkResizeHandle(item, x, y)) {
                state = State.DRAGGING_RESIZE;
                currentItem = item;
                // Save state for Undo
                oldX = item.getX();
                oldY = item.getY();
                oldSX = item.getScaleX();
                oldSY = item.getScaleY();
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
            // Handle Multi-Select Logic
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
            // Background Click
            if (!e.isControlDown()) {
                iModel.clearSelection();
            }
            // Start Creating new Star
            state = State.DRAGGING_CREATE;
            Star newStar = new Star(x, y, 0.1);
            model.addItem(newStar);

            if (e.isControlDown()) iModel.addToSelection(newStar);
            else iModel.setSelected(newStar);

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
                        // Resizing logic for new star
                        double newScaleX = width / (Star.INITIAL_RADIUS * 2);
                        double newScaleY = height / (Star.INITIAL_RADIUS * 2);
                        currentItem.setScaleX(newScaleX);
                        currentItem.setScaleY(newScaleY);
                        currentItem.setX(startX + width/2);
                        currentItem.setY(startY + height/2);
                        model.notifyChange();
                    }
                }
                break;

            case DRAGGING_MOVE:
                totalDx += dx;
                totalDy += dy;
                for (Groupable item : iModel.getSelection()) {
                    item.move(dx, dy);
                }
                model.notifyChange();
                break;

            case DRAGGING_RESIZE:
                if (currentItem != null) {
                    performAnchoredResize(currentItem, x, y);
                    model.notifyChange();
                }
                break;

            case DRAGGING_ROTATE:
                double angleDelta = dx; // 1 pixel = 1 degree
                totalRotation += angleDelta;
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
        // Commit actions to Undo Stack
        switch (state) {
            case DRAGGING_CREATE:
                iModel.addCommand(new CreateCommand(model, currentItem));
                break;

            case DRAGGING_MOVE:
                if (Math.abs(totalDx) > 0.1 || Math.abs(totalDy) > 0.1) {
                    List<Groupable> movedItems = new ArrayList<>(iModel.getSelection());
                    iModel.addCommand(new MoveCommand(movedItems, totalDx, totalDy));
                }
                break;

            case DRAGGING_ROTATE:
                if (Math.abs(totalRotation) > 0.1) {
                    List<Groupable> rotatedItems = new ArrayList<>(iModel.getSelection());
                    iModel.addCommand(new RotateCommand(rotatedItems, totalRotation));
                }
                break;

            case DRAGGING_RESIZE:
                if (currentItem != null) {
                    iModel.addCommand(new ResizeCommand(currentItem,
                            oldX, oldY, oldSX, oldSY,
                            currentItem.getX(), currentItem.getY(), currentItem.getScaleX(), currentItem.getScaleY()));
                }
                break;
        }
        state = State.READY;
    }

    public void handleKeyPressed(KeyEvent e) {
        // Z = Undo
        if (e.getCode() == KeyCode.Z) {
            iModel.undo();
            return;
        }
        // R = Redo
        if (e.getCode() == KeyCode.R) {
            iModel.redo();
            return;
        }

        // Delete Logic
        if (e.getCode() == KeyCode.DELETE || e.getCode() == KeyCode.BACK_SPACE) {
            List<Groupable> toDelete = new ArrayList<>(iModel.getSelection());
            if (!toDelete.isEmpty()) {
                Command cmd = new DeleteCommand(model, toDelete);
                cmd.doIt();
                iModel.addCommand(cmd);
                iModel.clearSelection();
            }
        }

        // G = Group
        if (e.getCode() == KeyCode.G) {
            if (iModel.getSelection().size() > 1) {
                List<Groupable> selected = new ArrayList<>(iModel.getSelection());

                // Calculate Visual Center of selection
                double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
                double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;

                for (Groupable item : selected) {
                    double[] b = item.getBounds();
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

                // Execute Command
                Command cmd = new GroupCommand(model, group, selected);
                cmd.doIt();
                iModel.addCommand(cmd);

                iModel.setSelected(group);
            }
        }

        // U = Ungroup
        if (e.getCode() == KeyCode.U) {
            StarGroup targetGroup = null;
            // Find first group in selection
            for (Groupable item : iModel.getSelection()) {
                if (item instanceof StarGroup) {
                    targetGroup = (StarGroup) item;
                    break;
                }
            }

            if (targetGroup != null) {
                UngroupCommand cmd = new UngroupCommand(model, targetGroup);
                cmd.doIt();
                iModel.addCommand(cmd);

                // Select the newly freed children
                iModel.clearSelection();
                for (Groupable child : targetGroup.getChildren()) {
                    iModel.addToSelection(child);
                }
            }
        }
    }

    // Helpers

    /**
     * Calculates freeform resizing logic.
     * Projects the mouse drag vector onto the object's local rotated X/Y axes
     * to determine independent scaling factors.
     */
    private void performAnchoredResize(Groupable s, double mx, double my) {
        Affine tPosRot = new Affine();
        tPosRot.appendTranslation(s.getX(), s.getY());
        tPosRot.appendRotation(s.getRotation());

        double[] b;
        if (s instanceof Star) {
            double r = Star.INITIAL_RADIUS;
            b = new double[]{-r, -r, r, r};
        } else {
            b = ((StarGroup)s).getLocalBounds();
        }

        // Calculate Anchor Position in World Space
        Point2D anchorWorld = tPosRot.transform(b[0] * s.getScaleX(), b[1] * s.getScaleY());

        // Vector from Anchor -> Mouse
        double dx = mx - anchorWorld.getX();
        double dy = my - anchorWorld.getY();

        double rads = Math.toRadians(s.getRotation());
        double cos = Math.cos(rads);
        double sin = Math.sin(rads);

        // Project vector onto Local Axes
        double newWidthProjected = dx * cos + dy * sin;
        double newHeightProjected = dx * (-sin) + dy * cos;

        double baseW = b[2] - b[0];
        double baseH = b[3] - b[1];
        if (baseW < 1) baseW = 1;
        if (baseH < 1) baseH = 1;

        double newScaleX = newWidthProjected / baseW;
        double newScaleY = newHeightProjected / baseH;

        if (newScaleX < 0.1) newScaleX = 0.1;
        if (newScaleY < 0.1) newScaleY = 0.1;

        s.setScaleX(newScaleX);
        s.setScaleY(newScaleY);

        // Reposition center so the Anchor Point stays fixed
        double localAnchorScaledX = b[0] * newScaleX;
        double localAnchorScaledY = b[1] * newScaleY;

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
        Point2D p = t.transform(midX, b[1] - 20/s.getScaleY());
        return new Point2D(mx, my).distance(p) <= 10;
    }
}