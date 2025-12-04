package org.example.a4;

import java.util.ArrayList;
import java.util.List;

/**
 * The Model.
 * Stores the list of all objects (Stars and StarGroups).
 */
public class StarModel {
    private ArrayList<Groupable> items;
    private PSManager psManager;

    public StarModel(PSManager psManager) {
        this.psManager = psManager;
        this.items = new ArrayList<>();
    }

    public void addItem(Groupable item) {
        items.add(item);
        notifyChange();
    }

    public void removeItem(Groupable item) {
        items.remove(item);
        notifyChange();
    }

    public List<Groupable> getItems() {
        return items;
    }

    // Helper to trigger view updates
    public void notifyChange() {
        psManager.notify(PSManager.MODEL_CHANGED);
    }
}