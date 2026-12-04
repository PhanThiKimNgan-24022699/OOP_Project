package group6.oop.bomberman.module.map;

import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.model.*;

public class EntityFactory {

    private EntityFactory() {
    }

    public static StaticObj createTile(char ch, int c, int r, ThemeFactory theme) {
        switch (ch) {
            case '#':
                return theme.createWall(c, r);
            case '*':
                return theme.createBrick(c, r);
            case 'x':
                return brickWith(theme, new Portal(c, r), c, r);
            case 's':
                return brickWith(theme, new SpeedItem(c, r), c, r);
            case 'f':
                return brickWith(theme, new FlameItem(c, r), c, r);
            case 'b':
                return brickWith(theme, new BombItem(c, r), c, r);
            case 'h':
                return brickWith(theme, new HeartItem(c, r), c, r);
            default:
                return theme.createGrass(c, r);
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

    private static Brick brickWith(ThemeFactory theme, StaticObj hidden, int c, int r) {
        Brick b = theme.createBrick(c, r);
        b.setHidden(hidden);
        return b;
    }
}
