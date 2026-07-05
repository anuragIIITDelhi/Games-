package com.example.newsnakegame;
//package com.example.snakegameproject;

import javafx.application.Application;
import javafx.stage.Stage;

public class Launcher extends Application {

    @Override
    public void start(Stage stage) {
        // Start with splash screen
        SplashScreen splash = new SplashScreen(stage);
        splash.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
