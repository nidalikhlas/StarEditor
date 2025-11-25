package org.example.a4;

import java.util.HashSet;
import java.util.Set;

public class InteractionModel {
    private PSManager psManager;
    private Set<Star> selection;

    public InteractionModel(PSManager psManager) {
        this.psManager = psManager;
        this.selection = new HashSet<>();
    }

    public void setSelected(Star s) {
        selection.clear();
        if (s != null) {
            selection.add(s);
        }
        psManager.notify(PSManager.SELECTION_CHANGED);
    }

    public void clearSelection() {
        selection.clear();
        psManager.notify(PSManager.SELECTION_CHANGED);
    }

    public boolean isSelected(Star s) {
        return selection.contains(s);
    }

    public Set<Star> getSelection() {
        return selection;
    }
}
