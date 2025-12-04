package org.example.a4.Command;

import org.example.a4.Groupable;
import org.example.a4.StarModel;
import java.util.List;

public class DeleteCommand implements Command {
    private StarModel model;
    private List<Groupable> items;

    public DeleteCommand(StarModel model, List<Groupable> items) {
        this.model = model;
        this.items = items;
    }

    @Override
    public void doIt() {
        for (Groupable item : items) {
            model.removeItem(item);
        }
    }

    @Override
    public void undoIt() {
        for (Groupable item : items) {
            model.addItem(item);
        }
    }
}