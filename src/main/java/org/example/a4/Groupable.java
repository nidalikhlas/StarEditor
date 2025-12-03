package org.example.a4;

import javafx.scene.canvas.GraphicsContext;

public interface Groupable {
    void draw(GraphicsContext gc, boolean selected);
    boolean contains(double x, double y);

    // transformations
    void move(double dx, double dy);
    void rotate(double dAngle);
    void setScale(double scale);
    double getScale();
    double getRotation();
    double getX();
    double getY();
    void setX(double x);
    void setY(double y);

    // bounding box (unrotated/local) logic for Grouping and Handles
    // returns {minX, minY, maxX, maxY} in local coordinates (or relative to parent)
    double[] getBounds();
}