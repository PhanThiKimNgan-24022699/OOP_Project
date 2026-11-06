package group6.oop.bomberman.module.map;

import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.model.Brick;
import group6.oop.bomberman.model.Player;
import group6.oop.bomberman.model.Portal;
import group6.oop.bomberman.model.Wall;

public class EntityFactory {

    public static GameObj create(char c, int col, int row) {
        switch (c) {
            case '#':
                return new Wall(col, row);

            case '*':
                return new Brick(col, row);

            case 'x':
                return new Portal(col, row);

            case 'p':
                return new Player(col, row);

            default:
                return null;
        }
    }
}
