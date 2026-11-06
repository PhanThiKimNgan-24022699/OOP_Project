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
    protected long nextMoveTime;

    protected int health = 1;

    public Enemy(int col, int row, Map map, long moveInterval) {
        super(col, row);

        this.map = map;
        this.moveInterval = moveInterval;
        this.nextMoveTime = System.nanoTime() + moveInterval;
    }

    @Override
    public void update() {

        if (removed) {
            return;
        }

        long now = System.nanoTime();

        if (now >= nextMoveTime) {
            moveRandomly();
            nextMoveTime = now + moveInterval;
        }
    }

    protected void moveRandomly() {

        List<Direction> directions = new ArrayList<>();

        directions.add(Direction.UP);
        directions.add(Direction.DOWN);
        directions.add(Direction.LEFT);
        directions.add(Direction.RIGHT);

        Collections.shuffle(directions, random);

        for (Direction direction : directions) {

            int nextCol = getCol() + direction.getDx();
            int nextRow = getRow() + direction.getDy();

            if (canMoveTo(nextCol, nextRow)) {

                x = nextCol * TILE_SIZE;
                y = nextRow * TILE_SIZE;

                return;
            }
        }
    }

    protected boolean canMoveTo(int col, int row) {

        StaticObj tile = map.getTile(col, row);

        if (tile == null) {
            return false;
        }

        if (!tile.isPassable()) {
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
