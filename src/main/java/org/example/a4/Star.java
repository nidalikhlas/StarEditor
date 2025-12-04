package org.example.a4;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.geometry.Point2D;

public class Star implements Groupable {
    private double x, y; // Center position
    // FIX 2: Freeform Resizing (Split Scale)
    private double scaleX;
    private double scaleY;
    private double rotation;

    private static WritableImage starBitmap;
    private static PixelReader pixelReader;
    private static final double BITMAP_SIZE = 200;
    private static final double BITMAP_CENTER = 100;
    public static final double INITIAL_RADIUS = 80;

    static {
        Canvas offscreen = new Canvas(BITMAP_SIZE, BITMAP_SIZE);
        GraphicsContext gc = offscreen.getGraphicsContext2D();

        gc.setFill(Color.BLACK);
        gc.fillRect(0,0, BITMAP_SIZE, BITMAP_SIZE);

        gc.translate(BITMAP_CENTER, BITMAP_CENTER);
        gc.setFill(Color.WHITE);

        double r = INITIAL_RADIUS;
        double innerR = r / 4.0;

        gc.beginPath();
        gc.moveTo(0, -r);
        gc.lineTo(innerR, -innerR);
        gc.lineTo(r, 0);
        gc.lineTo(innerR, innerR);
        gc.lineTo(0, r);
        gc.lineTo(-innerR, innerR);
        gc.lineTo(-r, 0);
        gc.lineTo(-innerR, -innerR);
        gc.closePath();
        gc.fill();

        starBitmap = new WritableImage((int)BITMAP_SIZE, (int)BITMAP_SIZE);
        offscreen.snapshot(null, starBitmap);
        pixelReader = starBitmap.getPixelReader();
    }

    public Star(double x, double y, double scale) {
        this.x = x;
        this.y = y;
        // FIX 2: Initialize both scales
        this.scaleX = scale;
        this.scaleY = scale;
        this.rotation = 0;
    }

    @Override
    public void draw(GraphicsContext gc, boolean selected) {
        gc.save();

        gc.translate(x, y);
        gc.rotate(rotation);
        // FIX 2: Use independent scales
        gc.scale(scaleX, scaleY);

        // Selection Feedback (Dashed Oval)
        gc.setStroke(selected ? Color.RED : Color.GREY);
        // Adjust line width to counteract scaling distortion roughly?
        // Using average scale is a decent approximation for visibility
        double avgScale = (scaleX + scaleY) / 2.0;
        gc.setLineWidth(2 / avgScale);
        gc.setLineDashes(5 / avgScale);

        gc.strokeOval(-INITIAL_RADIUS, -INITIAL_RADIUS, INITIAL_RADIUS * 2, INITIAL_RADIUS * 2);

        gc.setLineDashes(null);
        gc.setLineWidth(1);

        gc.setFill(Color.LIMEGREEN);

        double r = INITIAL_RADIUS;
        double innerR = r / 4.0;

        gc.beginPath();
        gc.moveTo(0, -r);
        gc.lineTo(innerR, -innerR);
        gc.lineTo(r, 0);
        gc.lineTo(innerR, innerR);
        gc.lineTo(0, r);
        gc.lineTo(-innerR, innerR);
        gc.lineTo(-r, 0);
        gc.lineTo(-innerR, -innerR);
        gc.closePath();
        gc.fill();
        gc.setStroke(Color.BLACK);
        gc.stroke();

        gc.restore();
    }

    @Override
    public boolean contains(double worldX, double worldY) {
        try {
            Affine t = new Affine();
            t.appendTranslation(x, y);
            t.appendRotation(rotation);
            // FIX 2: Transform with independent scales
            t.appendScale(scaleX, scaleY);

            Point2D localPoint = t.inverseTransform(worldX, worldY);

            double bx = localPoint.getX() + BITMAP_CENTER;
            double by = localPoint.getY() + BITMAP_CENTER;

            if (bx >= 0 && bx < BITMAP_SIZE && by >= 0 && by < BITMAP_SIZE) {
                Color c = pixelReader.getColor((int)bx, (int)by);
                return c.equals(Color.WHITE);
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

    @Override
    public double[] getBounds() {
        // FIX 2: Bounds logic with independent scales
        double rX = INITIAL_RADIUS * scaleX;
        double rY = INITIAL_RADIUS * scaleY;
        // Bounds relative to parent(0,0) assuming Star is Top-Level or relative to Group Center
        return new double[]{ x - rX, y - rY, x + rX, y + rY };
    }

    // Getters and Setters
    @Override public double getX() { return x; }
    @Override public void setX(double x) { this.x = x; }

    @Override public double getY() { return y; }
    @Override public void setY(double y) { this.y = y; }

    // FIX 2: New Accessors
    @Override public double getScaleX() { return scaleX; }
    @Override public void setScaleX(double scaleX) { this.scaleX = Math.max(0.1, scaleX); }

    @Override public double getScaleY() { return scaleY; }
    @Override public void setScaleY(double scaleY) { this.scaleY = Math.max(0.1, scaleY); }

    @Override public double getRotation() { return rotation; }
    public void setRotation(double rotation) { this.rotation = rotation; }

    public double getCanonicalRadius() { return INITIAL_RADIUS; }
}