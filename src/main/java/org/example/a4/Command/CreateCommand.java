package org.example.a4.Command;
import org.example.a4.Groupable;
import org.example.a4.StarModel;

public class CreateCommand implements Command {
    private StarModel model;
    private Groupable item;

    public CreateCommand(StarModel model, Groupable item) {
        this.model = model;
        this.item = item;
    }

    @Override
    public void doIt() {
        model.addItem(item);
    }

    @Override
    public void undoIt() {
        model.removeItem(item);
    }
}