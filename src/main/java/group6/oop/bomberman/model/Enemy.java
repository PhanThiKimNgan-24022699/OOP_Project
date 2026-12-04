package group6.oop.bomberman.model;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.module.map.Map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public abstract class Enemy extends GameObj {

    protected Map map;
    protected Random random = new Random();

    protected long moveInterval;
    protected long lastUpdateTime;

    protected int health = 1;

    private Direction currentDirection;

    private double targetX;
    private double targetY;

    protected double moveSpeed;

    public Enemy(int col, int row, Map map, long moveInterval) {
        super(col, row);

        this.map = map;
        this.moveInterval = moveInterval;
        this.moveSpeed = TILE_SIZE * 1_000_000_000.0 / moveInterval;

        this.targetX = x;
        this.targetY = y;
    }

    @Override
    public void update() {

        if (removed) {
            return;
        }

        long now = System.nanoTime();

        if (lastUpdateTime == 0) {
            lastUpdateTime = now;
            return;
        }

        long elapsed = Math.min(now - lastUpdateTime, 50_000_000L);
        lastUpdateTime = now;

        if (currentDirection == null) {
            chooseNextDirection();
        }

        if (currentDirection == null) {
            return;
        }

        double distance = moveSpeed * elapsed / 1_000_000_000.0;

        double remainingX = targetX - x;
        double remainingY = targetY - y;

        double remainingDistance = Math.abs(remainingX) + Math.abs(remainingY);

        if (distance >= remainingDistance) {
            x = targetX;
            y = targetY;
            currentDirection = null;
        } else {
            x += Math.signum(remainingX) * distance;
            y += Math.signum(remainingY) * distance;
        }
    }

    private void chooseNextDirection() {

        int col = (int) Math.round(x / TILE_SIZE);
        int row = (int) Math.round(y / TILE_SIZE);

        x = col * TILE_SIZE;
        y = row * TILE_SIZE;

        Direction direction = chooseDirection();

        if (direction == null) {
            return;
        }

        int nextCol = col + direction.getDx();
        int nextRow = row + direction.getDy();

        if (!canMoveTo(nextCol, nextRow)) {
            return;
        }

        targetX = nextCol * TILE_SIZE;
        targetY = nextRow * TILE_SIZE;

        currentDirection = direction;
    }

    protected Direction chooseDirection() {

        List<Direction> directions = new ArrayList<>();

        directions.add(Direction.UP);
        directions.add(Direction.DOWN);
        directions.add(Direction.LEFT);
        directions.add(Direction.RIGHT);

        Collections.shuffle(directions, random);

        int col = (int) Math.round(x / TILE_SIZE);
        int row = (int) Math.round(y / TILE_SIZE);

        for (Direction direction : directions) {

            int nextCol = col + direction.getDx();
            int nextRow = row + direction.getDy();

            if (canMoveTo(nextCol, nextRow)) {
                return direction;
            }
        }

        return null;
    }

    protected boolean canMoveTo(int col, int row) {

        StaticObj tile = map.getTile(col, row);

        if (tile == null || !tile.isPassable()) {
            return false;
        }

        for (GameObj obj : map.getObjects()) {

            if (obj == this || obj.isRemoved()) {
                continue;
            }

            if (obj instanceof Bomb
                    && obj.getCol() == col
                    && obj.getRow() == row) {
                return false;
            }

            if (obj instanceof Enemy
                    && obj.getCol() == col
                    && obj.getRow() == row) {
                return false;
            }
        }

        return true;
    }

    public void takeDamage() {

        if (removed) {
            return;
        }

        health--;

        if (health <= 0) {
            remove();
        }
    }
}
