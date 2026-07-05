package com.example.newsnakegame;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HelloApplication extends Application {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int UNIT_SIZE = 25;
    private static final int BOARD_COLS = WIDTH / UNIT_SIZE;
    private static final int BOARD_ROWS = HEIGHT / UNIT_SIZE;
    private static final int SCOREBOARD_ROWS = 3; // Rows reserved for scoreboard
    private static final int BASE_SPEED = 8;
    private static final int MAX_SPEED = 20;
    private static final int SPEED_INCREMENT = 1;

    private GameManager game;
    private Canvas canvas;
    private GraphicsContext gc;
    private AnimationTimer gameLoop;
    private double lastUpdate = 0;
    private int currentSpeed = BASE_SPEED;
    private int previousScore = 0;
    private Image gameBackground;

    private List<Integer> scoreHistory = new ArrayList<>();
    private boolean gameOverShown = false;
    private boolean menuButtonHover = false;

    @Override
    public void start(Stage stage) {
        game = new GameManager(BOARD_COLS, BOARD_ROWS);

        try {
            gameBackground = new Image(getClass().getResourceAsStream("/images/game-bg.png"));
        } catch (Exception e) {
            gameBackground = null;
        }

        canvas = new Canvas(WIDTH, HEIGHT);
        gc = canvas.getGraphicsContext2D();

        // Mouse click for menu button
        canvas.setOnMouseClicked(event -> {
            if (event.getX() >= WIDTH - 100 && event.getX() <= WIDTH - 20 &&
                    event.getY() >= 10 && event.getY() <= 40) {
                gameLoop.stop();
                new HomeScreen(stage).show();
            }
        });

        canvas.setOnMouseMoved(event -> {
            menuButtonHover = (event.getX() >= WIDTH - 100 && event.getX() <= WIDTH - 20 &&
                    event.getY() >= 10 && event.getY() <= 40);
        });

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);

        // ============================================================
        // KEY HANDLER - FIXED 'R' KEY
        // ============================================================
        scene.setOnKeyPressed(event -> {
            KeyCode key = event.getCode();

            // R key for restart - ALWAYS works!
            if (key == KeyCode.R) {
                // Save current score to history
                if (game.getScore() > 0) {
                    scoreHistory.add(game.getScore());
                }
                game.restart();
                currentSpeed = BASE_SPEED;
                previousScore = 0;
                gameOverShown = false;
                return; // Don't process other keys
            }

            // ESC key for menu
            if (key == KeyCode.ESCAPE) {
                gameLoop.stop();
                new HomeScreen(stage).show();
                return;
            }

            // Movement keys (only when game is running)
            if (!game.isRunning()) return;

            Snake.Direction dir = game.getSnake().getDirection();
            if (key == KeyCode.UP && dir != Snake.Direction.DOWN)
                game.getSnake().setDirection(Snake.Direction.UP);
            else if (key == KeyCode.DOWN && dir != Snake.Direction.UP)
                game.getSnake().setDirection(Snake.Direction.DOWN);
            else if (key == KeyCode.LEFT && dir != Snake.Direction.RIGHT)
                game.getSnake().setDirection(Snake.Direction.LEFT);
            else if (key == KeyCode.RIGHT && dir != Snake.Direction.LEFT)
                game.getSnake().setDirection(Snake.Direction.RIGHT);
        });

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double seconds = now / 1_000_000_000.0;
                if (seconds - lastUpdate >= 1.0 / currentSpeed) {
                    game.update();
                    lastUpdate = seconds;

                    if (game.getScore() > previousScore) {
                        previousScore = game.getScore();
                        currentSpeed = Math.min(currentSpeed + SPEED_INCREMENT, MAX_SPEED);
                    }

                    if (!game.isRunning() && !gameOverShown) {
                        gameOverShown = true;
                        if (game.getScore() > 0) {
                            scoreHistory.add(game.getScore());
                        }
                    }
                }
                draw();
            }
        };
        gameLoop.start();

        stage.setTitle("Snake Game");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private void draw() {
        // Background
        if (gameBackground != null) {
            gc.drawImage(gameBackground, 0, 0, WIDTH, HEIGHT);
        } else {
            gc.setFill(Color.rgb(10, 10, 30));
            gc.fillRect(0, 0, WIDTH, HEIGHT);
        }

        // Draw game elements (only if they are in the game area)
        drawGameElements();

        // Draw scoreboard ON TOP
        drawScoreboard();

        // Draw Game Over
        if (!game.isRunning()) {
            drawGameOver();
        }
    }

    private void drawGameElements() {
        // Grid lines in game area
        gc.setStroke(Color.rgb(40, 40, 80, 0.15));
        gc.setLineWidth(0.5);
        for (int i = 0; i <= BOARD_COLS; i++) {
            gc.strokeLine(i * UNIT_SIZE, SCOREBOARD_ROWS * UNIT_SIZE, i * UNIT_SIZE, HEIGHT);
        }
        for (int i = SCOREBOARD_ROWS; i <= BOARD_ROWS; i++) {
            gc.strokeLine(0, i * UNIT_SIZE, WIDTH, i * UNIT_SIZE);
        }

        // Draw food
        Snake.Point foodPos = game.getFood().getPosition();
        double fx = foodPos.x * UNIT_SIZE;
        double fy = foodPos.y * UNIT_SIZE;

        gc.setFill(Color.rgb(255, 0, 0, 0.3));
        gc.fillOval(fx - 5, fy - 5, UNIT_SIZE + 10, UNIT_SIZE + 10);
        gc.setFill(Color.RED);
        gc.fillOval(fx + 2, fy + 2, UNIT_SIZE - 4, UNIT_SIZE - 4);
        gc.setFill(Color.rgb(255, 100, 100));
        gc.fillOval(fx + 6, fy + 6, UNIT_SIZE - 12, UNIT_SIZE - 12);

        // Draw snake
        for (int i = 0; i < game.getSnake().getBody().size(); i++) {
            Snake.Point p = game.getSnake().getBody().get(i);
            double x = p.x * UNIT_SIZE;
            double y = p.y * UNIT_SIZE;

            if (i == 0) {
                // ===== HEAD - ORANGE =====
                gc.setFill(Color.ORANGE);
                gc.fillRoundRect(x + 1, y + 1, UNIT_SIZE - 2, UNIT_SIZE - 2, 5, 5);

                // Eyes
                gc.setFill(Color.WHITE);
                Snake.Direction dir = game.getSnake().getDirection();
                if (dir == Snake.Direction.UP || dir == Snake.Direction.DOWN) {
                    gc.fillOval(x + 4, y + 5, 4, 4);
                    gc.fillOval(x + 17, y + 5, 4, 4);
                } else {
                    gc.fillOval(x + 5, y + 4, 4, 4);
                    gc.fillOval(x + 5, y + 17, 4, 4);
                }
                gc.setFill(Color.BLACK);
                if (dir == Snake.Direction.UP || dir == Snake.Direction.DOWN) {
                    gc.fillOval(x + 5, y + 6, 2, 2);
                    gc.fillOval(x + 18, y + 6, 2, 2);
                } else {
                    gc.fillOval(x + 6, y + 5, 2, 2);
                    gc.fillOval(x + 6, y + 18, 2, 2);
                }
            } else {
                // ===== BODY - GRADIENT FROM YELLOW TO DARK BLUE =====
                double t = (double) i / game.getSnake().getBody().size();
                int red = (int)(200 - t * 200);
                int green = (int)(200 - t * 180);
                int blue = (int)(t * 100);
                gc.setFill(Color.rgb(Math.max(red, 0), Math.max(green, 0), Math.max(blue, 0)));
                gc.fillRoundRect(x + 1, y + 1, UNIT_SIZE - 2, UNIT_SIZE - 2, 3, 3);
            }
        }

        // Draw a separator line between scoreboard and game
        gc.setStroke(Color.rgb(50, 255, 50, 0.2));
        gc.setLineWidth(1);
        gc.strokeLine(0, SCOREBOARD_ROWS * UNIT_SIZE, WIDTH, SCOREBOARD_ROWS * UNIT_SIZE);
    }

    private void drawScoreboard() {
        // Full width scoreboard background
        gc.setFill(Color.rgb(0, 0, 0, 0.9));
        gc.fillRect(0, 0, WIDTH, SCOREBOARD_ROWS * UNIT_SIZE);

        gc.setFill(Color.LIME);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.fillText("🏆 SCORE", 20, 30);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        gc.fillText(String.valueOf(game.getScore()), 140, 32);

        gc.setFill(Color.GOLD);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.fillText("⭐ BEST", 220, 30);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        gc.fillText(String.valueOf(game.getHighScore()), 320, 32);

        gc.setFill(Color.CYAN);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.fillText("⚡ SPEED", 420, 30);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        gc.fillText(String.valueOf(currentSpeed), 530, 32);

        gc.setFill(Color.rgb(200, 150, 255));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.fillText("📏 LENGTH", 600, 30);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        gc.fillText(String.valueOf(game.getSnake().getBody().size()), 720, 32);

        // Menu Button
        int btnX = WIDTH - 100;
        int btnY = 5;
        int btnWidth = 90;
        int btnHeight = 32;

        gc.setFill(menuButtonHover ? Color.rgb(255, 255, 255, 0.3) : Color.rgb(255, 255, 255, 0.15));
        gc.fillRoundRect(btnX, btnY, btnWidth, btnHeight, 8, 8);
        gc.setStroke(Color.rgb(255, 255, 255, 0.4));
        gc.setLineWidth(1);
        gc.strokeRoundRect(btnX, btnY, btnWidth, btnHeight, 8, 8);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        gc.fillText("📋 MENU", btnX + 16, btnY + 22);
    }

    private void drawGameOver() {
        // Dark overlay on game area only
        gc.setFill(Color.rgb(0, 0, 0, 0.85));
        gc.fillRect(0, SCOREBOARD_ROWS * UNIT_SIZE, WIDTH, HEIGHT - SCOREBOARD_ROWS * UNIT_SIZE);

        int panelWidth = 450;
        int panelHeight = 380;
        int panelX = (WIDTH - panelWidth) / 2;
        int panelY = SCOREBOARD_ROWS * UNIT_SIZE + (HEIGHT - SCOREBOARD_ROWS * UNIT_SIZE - panelHeight) / 2;

        gc.setFill(Color.rgb(15, 15, 35, 0.95));
        gc.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 25, 25);
        gc.setStroke(Color.rgb(255, 50, 50, 0.7));
        gc.setLineWidth(2);
        gc.strokeRoundRect(panelX, panelY, panelWidth, panelHeight, 25, 25);

        gc.setFill(Color.RED);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        gc.fillText("💀 GAME OVER", panelX + 50, panelY + 60);

        gc.setStroke(Color.rgb(255, 255, 255, 0.15));
        gc.setLineWidth(1);
        gc.strokeLine(panelX + 30, panelY + 80, panelX + panelWidth - 30, panelY + 80);

        int startY = panelY + 130;
        int spacing = 45;

        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        gc.setFill(Color.LIME);
        gc.fillText("🏆 Final Score", panelX + 40, startY);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        gc.fillText(String.valueOf(game.getScore()), panelX + panelWidth - 80, startY);

        startY += spacing;
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        gc.setFill(Color.GOLD);
        gc.fillText("⭐ Best Score", panelX + 40, startY);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        gc.fillText(String.valueOf(game.getHighScore()), panelX + panelWidth - 80, startY);

        startY += spacing;
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        gc.setFill(Color.CYAN);
        gc.fillText("⚡ Speed: " + currentSpeed, panelX + 140, startY);

        startY += spacing + 10;
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.setFill(Color.rgb(200, 200, 255, 0.8));
        gc.fillText("📊 Score History", panelX + 150, startY);

        startY += 25;
        if (scoreHistory.isEmpty()) {
            gc.setFill(Color.rgb(150, 150, 150, 0.6));
            gc.setFont(Font.font("Arial", 14));
            gc.fillText("No previous games", panelX + 160, startY);
        } else {
            String scores = "";
            List<Integer> reversed = new ArrayList<>(scoreHistory);
            Collections.reverse(reversed);
            for (int i = 0; i < reversed.size(); i++) {
                scores += reversed.get(i);
                if (i < reversed.size() - 1) scores += "  •  ";
            }
            gc.setFill(Color.rgb(150, 200, 255, 0.8));
            gc.setFont(Font.font("Arial", 13));

            if (scores.length() > 30) {
                String firstLine = scores.substring(0, Math.min(30, scores.length()));
                String secondLine = scores.substring(Math.min(30, scores.length()));
                gc.fillText(firstLine, panelX + 20, startY);
                gc.fillText(secondLine, panelX + 20, startY + 20);
            } else {
                gc.fillText(scores, panelX + 20, startY);
            }
        }

        startY += 50;
        gc.setFill(Color.rgb(255, 255, 255, 0.9));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        gc.fillText("Press 'R' to Restart", panelX + 120, startY);

        gc.setFill(Color.rgb(0, 255, 0, 0.1));
        gc.fillRoundRect(panelX + 110, startY - 15, 230, 30, 10, 10);
    }

    public static void main(String[] args) {
        launch(args);
    }
}