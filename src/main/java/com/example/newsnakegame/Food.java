package com.example.newsnakegame;

//package com.example.snakegameproject;

import java.util.List;
import java.util.Random;

public class Food {
    private Snake.Point position;
    private final Random random;
    private final int BOARD_COLS;
    private final int BOARD_ROWS;

    public Food(int cols, int rows) {
        this.BOARD_COLS = cols;
        this.BOARD_ROWS = rows;
        this.random = new Random();
        this.position = new Snake.Point(5, 5);
    }

    public Snake.Point getPosition() {
        return position;
    }

    public void spawn(List<Snake.Point> snakeBody, int gameStartRow) {
        int x, y;
        boolean onSnake;
        do {
            x = random.nextInt(BOARD_COLS);
            // Only spawn in the game area (below the scoreboard)
            y = gameStartRow + random.nextInt(BOARD_ROWS - gameStartRow);
            onSnake = false;
            for (Snake.Point p : snakeBody) {
                if (p.x == x && p.y == y) {
                    onSnake = true;
                    break;
                }
            }
        } while (onSnake);
        position = new Snake.Point(x, y);
    }
}
