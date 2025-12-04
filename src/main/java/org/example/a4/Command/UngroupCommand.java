package org.example.a4.Command;

import javafx.geometry.Point2D;
import javafx.scene.transform.Affine;
import org.example.a4.Groupable;
import org.example.a4.StarGroup;
import org.example.a4.StarModel;

import java.util.List;

public class UngroupCommand implements Command {
    private StarModel model;
    private StarGroup group;
    private List<Groupable> children;

    // to store group transform state at moment of ungroup
    private double gX, gY, gRot, gSX, gSY;

    public UngroupCommand(StarModel model, StarGroup group) {
        this.model = model;
        this.group = group;
        this.children = group.getChildren();

        this.gX = group.getX();
        this.gY = group.getY();
        this.gRot = group.getRotation();
        this.gSX = group.getScaleX();
        this.gSY = group.getScaleY();
    }

    @Override
    public void doIt() {
        model.removeItem(group);

        Affine t = new Affine();
        t.appendTranslation(gX, gY);
        t.appendRotation(gRot);
        t.appendScale(gSX, gSY);

        for (Groupable child : children) {
            Point2D p = t.transform(child.getX(), child.getY());
            child.setX(p.getX());
            child.setY(p.getY());

            child.rotate(gRot);
            child.setScaleX(child.getScaleX() * gSX);
            child.setScaleY(child.getScaleY() * gSY);

            model.addItem(child);
        }
    }

    @Override
    public void undoIt() {
        for (Groupable child : children) {
            model.removeItem(child);

            child.setScaleX(child.getScaleX() / gSX);
            child.setScaleY(child.getScaleY() / gSY);
            child.rotate(-gRot);
            try {
                Affine t = new Affine();
                t.appendTranslation(gX, gY);
                t.appendRotation(gRot);
                t.appendScale(gSX, gSY);
                Point2D local = t.inverseTransform(child.getX(), child.getY());
                child.setX(local.getX());
                child.setY(local.getY());
            } catch (Exception e) { e.printStackTrace(); }
        }

        model.addItem(group);
    }
}