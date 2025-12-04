package org.example.a4;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.geometry.Point2D;
import java.util.ArrayList;
import java.util.List;

public class StarGroup implements Groupable {
    private List<Groupable> children;
    private double x, y; // Group origin
    private double rotation;
    // FIX 2: Freeform Resizing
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
        // FIX 2: Use independent scales
        gc.scale(scaleX, scaleY);

        for (Groupable child : children) {
            child.draw(gc, false);
        }

        // Draw Group Bounding Box
        double[] b = getLocalBounds(); // minX, minY, maxX, maxY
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

    @Override
    public boolean contains(double worldX, double worldY) {
        try {
            Affine t = new Affine();
            t.appendTranslation(x, y);
            t.appendRotation(rotation);
            // FIX 2: Use independent scales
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

    // FIX 2: Scale Accessors
    @Override public void setScaleX(double scaleX) { this.scaleX = Math.max(0.1, scaleX); }
    @Override public void setScaleY(double scaleY) { this.scaleY = Math.max(0.1, scaleY); }
    @Override public double getScaleX() { return scaleX; }
    @Override public double getScaleY() { return scaleY; }

    @Override public double getRotation() { return rotation; }
    @Override public double getX() { return x; }
    @Override public void setX(double x) { this.x = x; }
    @Override public double getY() { return y; }
    @Override public void setY(double y) { this.y = y; }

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

    @Override
    public double[] getBounds() {
        double[] local = getLocalBounds();
        // FIX 2: Scale bounds by independent scales
        double lx = local[0] * scaleX;
        double ly = local[1] * scaleY;
        double rx = local[2] * scaleX;
        double ry = local[3] * scaleY;

        return new double[] { x + lx, y + ly, x + rx, y + ry };
    }
}