package org.example.a4.Command;

import org.example.a4.Groupable;

import java.util.List;

public class MoveCommand implements Command {
    private List<Groupable> items;
    private double dx, dy;

    public MoveCommand(List<Groupable> items, double dx, double dy) {
        this.items = items;
        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void doIt() {
        for (Groupable item : items) {
            item.move(dx, dy);
        }
    }

    @Override
    public void undoIt() {
        for (Groupable item : items) {
            item.move(-dx, -dy);
        }
    }
}