package org.example.a4;

import javafx.scene.canvas.GraphicsContext;

/**
 * Common interface for all objects in the editor (Individual Stars and Groups).
 * Allows the Composite pattern to treat single items and groups uniformly.
 */
public interface Groupable {
    void draw(GraphicsContext gc, boolean selected);
    boolean contains(double x, double y);

    // Basic Transformations
    void move(double dx, double dy);
    void rotate(double dAngle);

    // Independent Scaling (Freeform resize)
    void setScaleX(double scaleX);
    void setScaleY(double scaleY);
    double getScaleX();
    double getScaleY();

    double getRotation();
    double getX();
    double getY();
    void setX(double x);
    void setY(double y);

    // Returns the bounding box {minX, minY, maxX, maxY} relative to the parent's coordinate space.
    // Used for calculating group sizes and handle positions.
    double[] getBounds();
}