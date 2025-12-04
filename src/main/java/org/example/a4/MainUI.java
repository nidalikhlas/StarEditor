package org.example.a4;

import javafx.scene.layout.StackPane;

/**
 * Root container for the application.
 * Instantiates the MVC components and wires them together.
 */
public class MainUI extends StackPane {

    public MainUI() {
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