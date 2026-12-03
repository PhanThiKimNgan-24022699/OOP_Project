package group6.oop.bomberman.module.map;

import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.model.*;

public class EntityFactory {

    private EntityFactory() {
    }

    public static StaticObj createTile(char ch, int c, int r) {
        switch (ch) {
            case '#':
                return new Wall(c, r);
            case '*':
                return new Brick(c, r);
            case 'x':
                return brickWith(new Portal(c, r), c, r);
            case 's':
                return brickWith(new SpeedItem(c, r), c, r);
            case 'f':
                return brickWith(new FlameItem(c, r), c, r);
            case 'b':
                return brickWith(new BombItem(c, r), c, r);
            default:
                return new Grass(c, r);
        }
    }

    public static Enemy createEnemy(char ch, int c, int r, Map map) {
        switch (ch) {
            case '1':
                return new Balloom(c, r, map);
            case '2':
                return new Oneal(c, r, map);
            default:
                return null;
        }
    }

    private static Brick brickWith(StaticObj hidden, int c, int r) {
        Brick b = new Brick(c, r);
        b.setHidden(hidden);
        return b;
    }
}
