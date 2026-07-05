package com.example.newsnakegame;

//package com.example.snakegameproject; // CHANGE THIS

import java.util.ArrayList;
import java.util.List;

public class Snake {
    private final List<Point> body;
    private Direction direction;

    public Snake() {
        body = new ArrayList<>();
        direction = Direction.RIGHT;
        // Start with 3 segments in the middle
        body.add(new Point(12, 12));
        body.add(new Point(11, 12));
        body.add(new Point(10, 12));
    }

    public List<Point> getBody() {
        return body;
    }

    public Point getHead() {
        return body.get(0);
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction dir) {
        // Prevent 180-degree turn
        if ((direction == Direction.UP && dir != Direction.DOWN) ||
                (direction == Direction.DOWN && dir != Direction.UP) ||
                (direction == Direction.LEFT && dir != Direction.RIGHT) ||
                (direction == Direction.RIGHT && dir != Direction.LEFT)) {
            this.direction = dir;
        }
    }

    public void move() {
        Point head = getHead();
        Point newHead = new Point(head.x, head.y);

        switch (direction) {
            case UP:    newHead.y--; break;
            case DOWN:  newHead.y++; break;
            case LEFT:  newHead.x--; break;
            case RIGHT: newHead.x++; break;
        }

        // Insert new head at the front
        body.add(0, newHead);
    }

    public void grow() {
        // We already added the head in move(), so we just keep the tail (don't remove it)
        // But note: move() already removes the tail. So we call move(),
        // and then we DON'T remove the tail. We'll handle this in GameManager.
        // To make it cleaner, I'll add a flag, but for simplicity:
        // We'll just add the head and leave the tail alone.
    }

    public void removeTail() {
        body.remove(body.size() - 1);
    }

    public boolean checkSelfCollision() {
        Point head = getHead();
        for (int i = 1; i < body.size(); i++) {
            if (head.x == body.get(i).x && head.y == body.get(i).y) {
                return true;
            }
        }
        return false;
    }

    // Helper inner classes (Point and Direction)
    public static class Point {
        public int x, y;
        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }
}
