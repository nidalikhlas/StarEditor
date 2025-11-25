package org.example.a4;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PSManager {
    public static final String MODEL_CHANGED = "MODEL_CHANGED";
    public static final String SELECTION_CHANGED = "SELECTION_CHANGED";

    private final Map<String, List<Runnable>> subscribers;

    public PSManager() {
        subscribers = new HashMap<>();
    }

    public void subscribe(String topic, Runnable subscriber) {
        subscribers.computeIfAbsent(topic, k -> new ArrayList<>()).add(subscriber);
    }

    public void notify(String topic) {
        if (subscribers.containsKey(topic)) {
            for (Runnable subscriber : subscribers.get(topic)) {
                subscriber.run();
            }
        }
    }
}