package org.example.a4;

import javafx.scene.canvas.GraphicsContext;

public interface Groupable {
    void draw(GraphicsContext gc, boolean selected);
    boolean contains(double x, double y);

    // transformations
    void move(double dx, double dy);
    void rotate(double dAngle);

    // Splitting scale into ScaleX and ScaleY for independent scaling
    void setScaleX(double scaleX);
    void setScaleY(double scaleY);
    double getScaleX();
    double getScaleY();

    double getRotation();
    double getX();
    double getY();
    void setX(double x);
    void setY(double y);

    // bounding box (unrotated/local) logic for Grouping and Handles
    // returns {minX, minY, maxX, maxY} in local coordinates (or relative to parent)
    double[] getBounds();
}