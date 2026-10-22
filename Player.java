package group6.oop.bomberman;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Player extends PlayerObj {

    private static final double DEFAULT_SPEED = 2.0;

    private boolean movingUp;
    private boolean movingDown;
    private boolean movingLeft;
    private boolean movingRight;

    public Player(int col, int row) {
        super(col, row, DEFAULT_SPEED);
        color = Color.ORANGE;
    }

    public void setMoving(Direction direction, boolean moving) {
        switch (direction) {
            case UP:
                movingUp = moving;
                break;

            case DOWN:
                movingDown = moving;
                break;

            case LEFT:
                movingLeft = moving;
                break;

            case RIGHT:
                movingRight = moving;
                break;
        }
    }

    @Override
    public void move() {
        double dx = 0;
        double dy = 0;

        if (movingUp) {
            dy -= speed;
            direction = Direction.UP;
        }

        if (movingDown) {
            dy += speed;
            direction = Direction.DOWN;
        }

        if (movingLeft) {
            dx -= speed;
            direction = Direction.LEFT;
        }

        if (movingRight) {
            dx += speed;
            direction = Direction.RIGHT;
        }

        // Không để tốc độ đi chéo nhanh hơn đi thẳng
        if (dx != 0 && dy != 0) {
            dx /= Math.sqrt(2);
            dy /= Math.sqrt(2);
        }

        x += dx;
        y += dy;
    }

    @Override
    public void update() {
        move();
    }

    @Override
    public void render(GraphicsContext gc) {
        // Vẽ nhân vật tạm thời bằng hình tròn
        gc.setFill(Color.ORANGE);
        gc.fillOval(
                x + 4,
                y + 4,
                GameObj.TILE_SIZE - 8,
                GameObj.TILE_SIZE - 8
        );

        // Vẽ mắt để nhận biết hướng nhìn
        gc.setFill(Color.BLACK);

        switch (direction) {
            case UP:
                gc.fillOval(x + 9, y + 7, 4, 4);
                gc.fillOval(x + 19, y + 7, 4, 4);
                break;

            case DOWN:
                gc.fillOval(x + 9, y + 21, 4, 4);
                gc.fillOval(x + 19, y + 21, 4, 4);
                break;

            case LEFT:
                gc.fillOval(x + 7, y + 10, 4, 4);
                gc.fillOval(x + 7, y + 20, 4, 4);
                break;

            case RIGHT:
                gc.fillOval(x + 21, y + 10, 4, 4);
                gc.fillOval(x + 21, y + 20, 4, 4);
                break;
        }
    }
}