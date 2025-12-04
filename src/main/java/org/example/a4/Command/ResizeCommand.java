package org.example.a4.Command;
import org.example.a4.Groupable;

public class ResizeCommand implements Command {
    private Groupable item;
    private double oldX, oldY, oldSX, oldSY;
    private double newX, newY, newSX, newSY;

    public ResizeCommand(Groupable item, double oldX, double oldY, double oldSX, double oldSY, double newX, double newY, double newSX, double newSY) {
        this.item = item;
        this.oldX = oldX;
        this.oldY = oldY;
        this.oldSX = oldSX;
        this.oldSY = oldSY;
        this.newX = newX;
        this.newY = newY;
        this.newSX = newSX;
        this.newSY = newSY;
    }

    @Override
    public void doIt() {
        item.setX(newX);
        item.setY(newY);
        item.setScaleX(newSX);
        item.setScaleY(newSY);
    }

    @Override
    public void undoIt() {
        item.setX(oldX);
        item.setY(oldY);
        item.setScaleX(oldSX);
        item.setScaleY(oldSY);
    }
}