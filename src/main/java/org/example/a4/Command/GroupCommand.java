package org.example.a4.Command;

import org.example.a4.Groupable;
import org.example.a4.StarGroup;
import org.example.a4.StarModel;

import java.util.List;

public class GroupCommand implements Command {
    private StarModel model;
    private StarGroup group;
    private List<Groupable> items;
    private double groupX, groupY;

    public GroupCommand(StarModel model, StarGroup group, List<Groupable> items) {
        this.model = model;
        this.group = group;
        this.items = items;
        this.groupX = group.getX();
        this.groupY = group.getY();
    }

    @Override
    public void doIt() {
        for (Groupable item : items) {
            item.setX(item.getX() - groupX);
            item.setY(item.getY() - groupY);
            group.addChild(item);
            model.removeItem(item);
        }
        model.addItem(group);
    }

    @Override
    public void undoIt() {
        model.removeItem(group);
        for (Groupable item : items) {
            group.removeChild(item);
            item.setX(item.getX() + groupX);
            item.setY(item.getY() + groupY);
            model.addItem(item);
        }
    }
}
