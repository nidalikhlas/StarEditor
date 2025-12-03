package org.example.a4;

import java.util.HashSet;
import java.util.Set;

public class InteractionModel {
    private PSManager psManager;
    private Set<Groupable> selection;

    public InteractionModel(PSManager psManager) {
        this.psManager = psManager;
        this.selection = new HashSet<>();
    }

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