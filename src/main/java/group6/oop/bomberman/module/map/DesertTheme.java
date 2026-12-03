package group6.oop.bomberman.module.map;

import group6.oop.bomberman.model.Brick;
import group6.oop.bomberman.model.Grass;
import group6.oop.bomberman.model.Wall;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class DesertTheme implements ThemeFactory {
    private static final Color SAND = Color.rgb(230, 160, 60, 0.45);

    @Override
    public Wall createWall(int c, int r) {
        return new DesertWall(c, r);
    }

    @Override
    public Brick createBrick(int c, int r) {
        return new DesertBrick(c, r);
    }

    @Override
    public Grass createGrass(int c, int r) {
        return new DesertGrass(c, r);
    }

    static class DesertWall extends Wall {
        DesertWall(int c, int r) {
            super(c, r);
        }

        @Override
        public void render(GraphicsContext gc) {
            super.render(gc);
            gc.setFill(SAND);
            gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }

    static class DesertBrick extends Brick {
        DesertBrick(int c, int r) {
            super(c, r);
        }

        @Override
        public void render(GraphicsContext gc) {
            super.render(gc);
            gc.setFill(SAND);
            gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }

    static class DesertGrass extends Grass {
        DesertGrass(int c, int r) {
            super(c, r);
        }

        @Override
        public void render(GraphicsContext gc) {
            super.render(gc);
            gc.setFill(Color.rgb(240, 190, 90, 0.75));
            gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }
}
