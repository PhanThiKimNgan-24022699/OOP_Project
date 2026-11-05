package group6.oop.bomberman;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class Player extends PlayerObj {

    private static final int MOVE_DISTANCE = GameObj.TILE_SIZE;

    private List<GameObj> worldObjects;

    private double worldWidth;
    private double worldHeight;

    private int health = 3;

    private static final long INVULNERABLE_TIME =
            1_000_000_000L;

    private long lastDamageTime = 0;

    public Player(int col, int row) {
        super(col, row, 1);

        color = Color.ORANGE;
    }

    public void setWorld(
            List<GameObj> objects,
            double width,
            double height
    ) {
        this.worldObjects = objects;
        this.worldWidth = width;
        this.worldHeight = height;
    }

    public void moveOneTile(Direction newDirection) {

        if (newDirection == null || isDead()) {
            return;
        }

        direction = newDirection;

        double nextX =
                x + newDirection.getDx() * MOVE_DISTANCE;

        double nextY =
                y + newDirection.getDy() * MOVE_DISTANCE;

        if (nextX < 0
                || nextY < 0
                || nextX + TILE_SIZE > worldWidth
                || nextY + TILE_SIZE > worldHeight) {
            return;
        }

        if (canMoveTo(nextX, nextY)) {
            x = nextX;
            y = nextY;
        }
    }

    private boolean canMoveTo(double nextX, double nextY) {

        if (worldObjects == null) {
            return true;
        }

        double inset = 5;

        double left = nextX + inset;
        double right = nextX + TILE_SIZE - inset;
        double top = nextY + inset;
        double bottom = nextY + TILE_SIZE - inset;

        for (GameObj obj : worldObjects) {

            if (obj == this || obj.isRemoved()) {
                continue;
            }

            if (obj instanceof Bomb) {

                boolean currentlyOverlapping =
                        x + inset < obj.x + TILE_SIZE
                                && x + TILE_SIZE - inset > obj.x
                                && y + inset < obj.y + TILE_SIZE
                                && y + TILE_SIZE - inset > obj.y;

                if (currentlyOverlapping) {
                    continue;
                }

                boolean hitBomb =
                        left < obj.x + TILE_SIZE
                                && right > obj.x
                                && top < obj.y + TILE_SIZE
                                && bottom > obj.y;

                if (hitBomb) {
                    return false;
                }
            }

            if (obj instanceof StaticObj
                    && !((StaticObj) obj).isPassable()) {

                boolean collision =
                        left < obj.x + TILE_SIZE
                                && right > obj.x
                                && top < obj.y + TILE_SIZE
                                && bottom > obj.y;

                if (collision) {
                    return false;
                }
            }
        }

        return true;
    }

    public void takeDamage() {

        if (isDead()) {
            return;
        }

        long now = System.nanoTime();

        if (now - lastDamageTime < INVULNERABLE_TIME) {
            return;
        }

        health--;

        lastDamageTime = now;

        System.out.println("Player mất máu! Máu còn lại: " + health);

        if (health <= 0) {
            System.out.println("PLAYER GAME OVER!");
        }
    }

    public int getHealth() {
        return health;
    }

    public boolean isDead() {
        return health <= 0;
    }

    @Override
    public void move() {
    }

    @Override
    public void update() {
    }

    @Override
    public void render(GraphicsContext gc) {

        if (isDead()) {
            return;
        }

        boolean invulnerable =
                System.nanoTime() - lastDamageTime
                        < INVULNERABLE_TIME;

        if (invulnerable
                && (System.currentTimeMillis() / 100) % 2 == 0) {
            return;
        }

        gc.setFill(Color.ORANGE);

        gc.fillOval(
                x + 4,
                y + 4,
                TILE_SIZE - 8,
                TILE_SIZE - 8
        );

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
