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
