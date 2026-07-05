package com.example.newsnakegame;

//package com.example.snakegameproject;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class HomeScreen {

    private Stage stage;

    public HomeScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        // Load background image
        Image backgroundImage = new Image(getClass().getResourceAsStream("/images/background.png"));
        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.setFitWidth(800);
        backgroundView.setFitHeight(600);
        backgroundView.setPreserveRatio(false);

        // Title
        Text title = new Text("🐍 SNAKE GAME 🐍");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        title.setFill(Color.LIME);
        title.setStroke(Color.DARKGREEN);
        title.setStrokeWidth(2);

        // Play Button
        Button playButton = new Button("▶ PLAY");
        playButton.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        playButton.setStyle(
                "-fx-background-color: #4CAF50; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 15 50 15 50; " +
                        "-fx-background-radius: 30; " +
                        "-fx-cursor: hand;"
        );
        playButton.setOnAction(event -> {
            // Start the game
            HelloApplication game = new HelloApplication();
            try {
                game.start(stage);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Hover effect for button
        playButton.setOnMouseEntered(e -> {
            playButton.setStyle(
                    "-fx-background-color: #45a049; " +
                            "-fx-text-fill: white; " +
                            "-fx-padding: 15 50 15 50; " +
                            "-fx-background-radius: 30; " +
                            "-fx-cursor: hand;"
            );
        });
        playButton.setOnMouseExited(e -> {
            playButton.setStyle(
                    "-fx-background-color: #4CAF50; " +
                            "-fx-text-fill: white; " +
                            "-fx-padding: 15 50 15 50; " +
                            "-fx-background-radius: 30; " +
                            "-fx-cursor: hand;"
            );
        });

        // Layout
        VBox vbox = new VBox(30);
        vbox.setAlignment(Pos.CENTER);
        vbox.getChildren().addAll(title, playButton);

        StackPane root = new StackPane();
        root.getChildren().addAll(backgroundView, vbox);

        Scene scene = new Scene(root, 800, 600);

        stage.setScene(scene);
        stage.setTitle("Snake Game - Home");
        stage.show();
    }
}
