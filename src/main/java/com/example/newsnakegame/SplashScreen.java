package com.example.newsnakegame;

//package com.example.snakegameproject;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SplashScreen {

    private Stage stage;

    public SplashScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        // Load the splash image
        Image splashImage = new Image(getClass().getResourceAsStream("/images/splash.png"));
        ImageView imageView = new ImageView(splashImage);
        imageView.setFitWidth(800);
        imageView.setFitHeight(600);
        imageView.setPreserveRatio(false);

        StackPane root = new StackPane(imageView);
        Scene scene = new Scene(root, 800, 600);

        stage.setScene(scene);
        stage.setTitle("Snake Game");
        stage.show();

        // Wait 3 seconds, then go to home screen
        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(event -> {
            HomeScreen homeScreen = new HomeScreen(stage);
            homeScreen.show();
        });
        delay.play();
    }
}
