package org.example.a4;

import javafx.scene.layout.StackPane;

public class MainUI extends StackPane {

    public MainUI() {
        // Initialize MVC components
        PSManager psManager = new PSManager();
        StarModel model = new StarModel(psManager);
        InteractionModel iModel = new InteractionModel(psManager);

        StarView view = new StarView(model, iModel);
        view.setupSubscription(psManager);

        StarController controller = new StarController(model, iModel);

        view.setController(controller);

        this.getChildren().add(view);
    }
}