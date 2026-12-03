package group6.oop.bomberman.module.map;

import group6.oop.bomberman.model.Brick;
import group6.oop.bomberman.model.Grass;
import group6.oop.bomberman.model.Wall;

public class GrassTheme implements ThemeFactory {
    @Override
    public Wall createWall(int c, int r) {
        return new Wall(c, r);
    }

    @Override
    public Brick createBrick(int c, int r) {
        return new Brick(c, r);
    }

    @Override
    public Grass createGrass(int c, int r) {
        return new Grass(c, r);
    }
}
