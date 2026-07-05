package com.example.newsnakegame;

//package com.example.snakegameproject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameManager {
    private final Snake snake;
    private final Food food;
    private final int BOARD_COLS;
    private final int BOARD_ROWS;
    private final int GAME_START_ROW; // Where the game area starts (below scoreboard)
    private int score;
    private int highScore;
    private boolean running;

    public GameManager(int cols, int rows) {
        this.BOARD_COLS = cols;
        this.BOARD_ROWS = rows;
        this.GAME_START_ROW = 3; // Scoreboard takes 3 rows
        this.snake = new Snake();
        this.food = new Food(cols, rows);
        this.score = 0;
        this.highScore = 0;
        this.running = true;

        // Initialize snake in the game area (below scoreboard)
        initializeSnake();

        // Spawn first food in the game area
        food.spawn(snake.getBody(), GAME_START_ROW);
    }

    private void initializeSnake() {
        // Start snake in the middle of the game area
        int startX = BOARD_COLS / 2;
        int startY = GAME_START_ROW + (BOARD_ROWS - GAME_START_ROW) / 2;

        snake.getBody().clear();
        snake.getBody().add(new Snake.Point(startX, startY));
        snake.getBody().add(new Snake.Point(startX - 1, startY));
        snake.getBody().add(new Snake.Point(startX - 2, startY));
        snake.setDirection(Snake.Direction.RIGHT);
    }

    public Snake getSnake() { return snake; }
    public Food getFood() { return food; }
    public int getScore() { return score; }
    public int getHighScore() { return highScore; }
    public boolean isRunning() { return running; }

    public void update() {
        if (!running) return;

        // Move the snake
        snake.move();

        // Check wall collision (including scoreboard area)
        Snake.Point head = snake.getHead();
        if (head.x < 0 || head.x >= BOARD_COLS ||
                head.y < GAME_START_ROW || head.y >= BOARD_ROWS) {
            running = false;
            return;
        }

        // Check food collision
        Snake.Point foodPos = food.getPosition();
        if (head.x == foodPos.x && head.y == foodPos.y) {
            score++;
            if (score > highScore) highScore = score;
            food.spawn(snake.getBody(), GAME_START_ROW);
        } else {
            snake.removeTail();
        }

        // Check self collision
        if (snake.checkSelfCollision()) {
            running = false;
        }
    }

    public void restart() {
        // Reset everything
        snake.getBody().clear();
        initializeSnake();
        running = true;
        score = 0;
        food.spawn(snake.getBody(), GAME_START_ROW);
    }
}