package group6.oop.bomberman.model;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.module.map.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class Player extends PlayerObj {

    private static final int MOVE_DISTANCE = GameObj.TILE_SIZE;

    private List<GameObj> worldObjects;
    private Map map;

    private double worldWidth;
    private double worldHeight;

    private int health = 3;

    private static final long INVULNERABLE_TIME =
            1_000_000_000L;

    private long lastDamageTime = 0;
    private int bombCount = 1;
    private int flameRange = 1;
    private long moveInterval = 180_000_000L;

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

    public void setMap(Map map) {
        this.map = map;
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
        if (map != null && !map.canMoveTo(nextX, nextY)) {
            return false;
        }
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
                        x + inset < obj.getX() + TILE_SIZE
                                && x + TILE_SIZE - inset > obj.getX()
                                && y + inset < obj.getY() + TILE_SIZE
                                && y + TILE_SIZE - inset > obj.getY();

                if (currentlyOverlapping) {
                    continue;
                }

                boolean hitBomb =
                        left < obj.getX() + TILE_SIZE
                                && right > obj.getX()
                                && top < obj.getY() + TILE_SIZE
                                && bottom > obj.getY();

                if (hitBomb) {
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

    public void increaseSpeed() {
        if (moveInterval > 80_000_000L) {
            moveInterval -= 40_000_000L;
        }
    }

    public void increaseBombCount() {
        bombCount++;
    }

    public void increaseFlameRange() {
        flameRange++;
    }

    public int getBombCount() {
        return bombCount;
    }

    public int getFlameRange() {
        return flameRange;
    }

    public long getMoveInterval() {
        return moveInterval;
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
