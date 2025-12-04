package org.example.a4;

import org.example.a4.Command.Command;

import java.util.HashSet;
import java.util.Set;
import java.util.Stack;

public class InteractionModel {
    private PSManager psManager;
    private Set<Groupable> selection;

    // Undo/Redo Stacks
    private Stack<Command> undoStack;
    private Stack<Command> redoStack;

    public InteractionModel(PSManager psManager) {
        this.psManager = psManager;
        this.selection = new HashSet<>();
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
    }

    // undo redo management

    public void addCommand(Command c) {
        undoStack.push(c);
        redoStack.clear();
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            Command c = undoStack.pop();
            c.undoIt();
            redoStack.push(c);
            psManager.notify(PSManager.MODEL_CHANGED);
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            Command c = redoStack.pop();
            c.doIt();
            undoStack.push(c);
            psManager.notify(PSManager.MODEL_CHANGED);
        }
    }

    // managing selections.

    public void addToSelection(Groupable item) {
        if (item != null) {
            selection.add(item);
            psManager.notify(PSManager.SELECTION_CHANGED);
        }
    }

    public void removeFromSelection(Groupable item) {
        if (item != null) {
            selection.remove(item);
            psManager.notify(PSManager.SELECTION_CHANGED);
        }
    }

    public void setSelected(Groupable item) {
        selection.clear();
        if (item != null) {
            selection.add(item);
        }
        psManager.notify(PSManager.SELECTION_CHANGED);
    }

    public void clearSelection() {
        selection.clear();
        psManager.notify(PSManager.SELECTION_CHANGED);
    }

    public boolean isSelected(Groupable item) {
        return selection.contains(item);
    }

    public Set<Groupable> getSelection() {
        return selection;
    }
}