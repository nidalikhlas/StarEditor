package org.example.a4;

import java.util.ArrayList;
import java.util.List;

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

    // Legacy support if needed, but better to use getItems
    public void addStar(Star s) { addItem(s); }
    public void removeStar(Star s) { removeItem(s); }

    public void notifyChange() {
        psManager.notify(PSManager.MODEL_CHANGED);
    }
}