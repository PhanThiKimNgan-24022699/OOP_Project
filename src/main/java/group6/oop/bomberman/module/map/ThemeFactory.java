package group6.oop.bomberman.module.map;

import group6.oop.bomberman.model.Brick;
import group6.oop.bomberman.model.Grass;
import group6.oop.bomberman.model.Wall;

public interface ThemeFactory {
    Wall createWall(int c, int r);
    Brick createBrick(int c, int r);
    Grass createGrass(int c, int r);
}
