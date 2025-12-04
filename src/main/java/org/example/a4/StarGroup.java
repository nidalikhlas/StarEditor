package org.example.a4;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.geometry.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Composite class holding multiple Groupable items.
 * Maintains its own local coordinate system (origin, rotation, scale).
 */
public class StarGroup implements Groupable {
    private List<Groupable> children;
    private double x, y; // Group origin
    private double rotation;
    private double scaleX;
    private double scaleY;

    public StarGroup() {
        this.children = new ArrayList<>();
        this.x = 0;
        this.y = 0;
        this.rotation = 0;
        this.scaleX = 1.0;
        this.scaleY = 1.0;
    }

    public void addChild(Groupable child) {
        children.add(child);
    }

    public void removeChild(Groupable child) {
        children.remove(child);
    }

    public List<Groupable> getChildren() {
        return children;
    }

    @Override
    public void draw(GraphicsContext gc, boolean selected) {
        gc.save();

        // Apply Group Transform
        gc.translate(x, y);
        gc.rotate(rotation);
        gc.scale(scaleX, scaleY);

        // Recursively draw children
        for (Groupable child : children) {
            child.draw(gc, false); // Children aren't technically selected; the group is.
        }

        // Draw Group Bounding Box
        double[] b = getLocalBounds();
        double w = b[2] - b[0];
        double h = b[3] - b[1];

        double avgScale = (scaleX + scaleY) / 2.0;
        gc.setLineDashes(5 / avgScale);
        gc.setLineWidth(2 / avgScale);

        if (selected) {
            gc.setStroke(Color.RED);
        } else {
            gc.setStroke(Color.GREY);
        }

        gc.strokeRect(b[0], b[1], w, h);

        gc.restore();
    }

    /**
     * Hit testing for groups involves transforming the world point into
     * the group's local space, then recursively asking children if they contain that local point.
     */
    @Override
    public boolean contains(double worldX, double worldY) {
        try {
            Affine t = new Affine();
            t.appendTranslation(x, y);
            t.appendRotation(rotation);
            t.appendScale(scaleX, scaleY);

            Point2D localP = t.inverseTransform(worldX, worldY);

            for (Groupable child : children) {
                if (child.contains(localP.getX(), localP.getY())) {
                    return true;
                }
            }
        } catch (NonInvertibleTransformException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void move(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    @Override
    public void rotate(double dAngle) {
        this.rotation += dAngle;
    }

    /**
     * Calculates the bounding box of all children combined,
     * in the Group's local coordinate system.
     */
    public double[] getLocalBounds() {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        if (children.isEmpty()) return new double[]{0,0,0,0};

        for (Groupable child : children) {
            double[] cb = child.getBounds();
            if (cb[0] < minX) minX = cb[0];
            if (cb[1] < minY) minY = cb[1];
            if (cb[2] > maxX) maxX = cb[2];
            if (cb[3] > maxY) maxY = cb[3];
        }
        return new double[]{ minX, minY, maxX, maxY };
    }

    /**
     * Returns the Group's bounds in the PARENT coordinate system.
     */
    @Override
    public double[] getBounds() {
        double[] local = getLocalBounds();
        // Scale local bounds by group scale
        double lx = local[0] * scaleX;
        double ly = local[1] * scaleY;
        double rx = local[2] * scaleX;
        double ry = local[3] * scaleY;

        // Translate to group position
        return new double[] { x + lx, y + ly, x + rx, y + ry };
    }

    // Accessors
    @Override public void setScaleX(double scaleX) { this.scaleX = Math.max(0.1, scaleX); }
    @Override public void setScaleY(double scaleY) { this.scaleY = Math.max(0.1, scaleY); }
    @Override public double getScaleX() { return scaleX; }
    @Override public double getScaleY() { return scaleY; }

    @Override public double getRotation() { return rotation; }
    @Override public double getX() { return x; }
    @Override public void setX(double x) { this.x = x; }
    @Override public double getY() { return y; }
    @Override public void setY(double y) { this.y = y; }
}