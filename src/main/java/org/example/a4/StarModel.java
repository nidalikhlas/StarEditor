package org.example.a4;

import java.util.ArrayList;
import java.util.List;

public class StarModel {
    private ArrayList<Star> stars;
    private PSManager psManager;

    public StarModel(PSManager psManager) {
        this.psManager = psManager;
        this.stars = new ArrayList<>();
    }

    public void addStar(Star s) {
        stars.add(s);
        notifyChange();
    }

    public void removeStar(Star s) {
        stars.remove(s);
        notifyChange();
    }

    public List<Star> getStars() {
        return stars;
    }

    public void notifyChange() {
        psManager.notify(PSManager.MODEL_CHANGED);
    }
}