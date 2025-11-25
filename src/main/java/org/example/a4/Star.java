package org.example.a4;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.geometry.Point2D;

public class Star {
    private double x, y; // Center position
    private double scale;
    private double rotation;

    private static WritableImage starBitmap;
    private static PixelReader pixelReader;
    private static final double BITMAP_SIZE = 200;
    private static final double BITMAP_CENTER = 100;
    public static final double INITIAL_RADIUS = 80;

    static {
        Canvas offscreen = new Canvas(BITMAP_SIZE, BITMAP_SIZE);
        GraphicsContext gc = offscreen.getGraphicsContext2D();

        // BG is black.
        gc.setFill(Color.BLACK);
        gc.fillRect(0,0, BITMAP_SIZE, BITMAP_SIZE);

        // Star is white.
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
        this.scale = scale;
        this.rotation = 0;
    }

    public void draw(GraphicsContext gc, boolean selected) {
        gc.save();

        // transformations
        gc.translate(x, y);
        gc.rotate(rotation);
        gc.scale(scale, scale);

        // drawing oval
        gc.setStroke(selected ? Color.RED : Color.GREY);
        gc.setLineWidth(2 / scale);
        gc.setLineDashes(5 / scale);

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

    public boolean contains(double worldX, double worldY) {
        try {
            // Create the transform representing the Star's current state
            Affine t = new Affine();
            t.appendTranslation(x, y);
            t.appendRotation(rotation);
            t.appendScale(scale, scale);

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

    // Getters and Setters
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getScale() { return scale; }
    public void setScale(double scale) {
        this.scale = Math.max(0.1, scale);
    }

    public double getRotation() { return rotation; }
    public void setRotation(double rotation) { this.rotation = rotation; }

    public double getCanonicalRadius() { return INITIAL_RADIUS; }
}