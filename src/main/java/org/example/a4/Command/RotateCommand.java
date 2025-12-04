package org.example.a4.Command;

import org.example.a4.Groupable;

import java.util.List;

public class RotateCommand implements Command {
    private List<Groupable> items;
    private double angle;

    public RotateCommand(List<Groupable> items, double angle) {
        this.items = items;
        this.angle = angle;
    }

    @Override
    public void doIt() {
        for (Groupable item : items) {
            item.rotate(angle);
        }
    }

    @Override
    public void undoIt() {
        for (Groupable item : items) {
            item.rotate(-angle);
        }
    }
}