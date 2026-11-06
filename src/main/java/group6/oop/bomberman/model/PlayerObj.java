package group6.oop.bomberman.model;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.component.GameObj;

public abstract class PlayerObj extends GameObj {

    protected double speed;
    protected Direction direction;

    public PlayerObj(int col, int row, double speed) {
        super(col, row);

        this.speed = speed;
        this.direction = Direction.DOWN;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        if (speed > 0) {
            this.speed = speed;
        }
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        if (direction != null) {
            this.direction = direction;
        }
    }

    public abstract void move();
}
