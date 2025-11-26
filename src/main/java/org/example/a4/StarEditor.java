package org.example.a4;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class StarEditor extends Application {

    @Override
    public void start(Stage stage) {
        MainUI mainUI = new MainUI();
        Scene scene = new Scene(mainUI, 1500, 900);
        stage.setTitle("Star Editor");
        stage.setScene(scene);
        stage.show();
        mainUI.requestFocus();
    }

    public static void main(String[] args) {
        launch();
    }
}