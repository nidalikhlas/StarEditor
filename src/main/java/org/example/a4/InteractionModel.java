package org.example.a4;

import org.example.a4.Command.Command;

import java.util.HashSet;
import java.util.Set;
import java.util.Stack;

/**
 * Stores transient application state, such as the current selection
 * and the Undo/Redo history.
 */
public class InteractionModel {
    private PSManager psManager;
    private Set<Groupable> selection;

    // Command Stacks for Undo/Redo
    private Stack<Command> undoStack;
    private Stack<Command> redoStack;

    public InteractionModel(PSManager psManager) {
        this.psManager = psManager;
        this.selection = new HashSet<>();
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
    }

    // Undo / Redo Logic

    /**
     * Executes a new command and pushes it onto the undo stack.
     * Clears the redo stack because a new action invalidates future history.
     */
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

    // Selection Logic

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