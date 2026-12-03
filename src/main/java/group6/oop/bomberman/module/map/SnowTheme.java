package group6.oop.bomberman.module.map;

import group6.oop.bomberman.model.Brick;
import group6.oop.bomberman.model.Grass;
import group6.oop.bomberman.model.Wall;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class SnowTheme implements ThemeFactory {
    private static final Color SNOW = Color.rgb(200, 255, 255, 0.40);

    @Override
    public Wall createWall(int c, int r) {
        return new SnowWall(c, r);
    }

    @Override
    public Brick createBrick(int c, int r) {
        return new SnowBrick(c, r);
    }

    @Override
    public Grass createGrass(int c, int r) {
        return new SnowGrass(c, r);
    }

    static class SnowWall extends Wall {
        SnowWall(int c, int r) {
            super(c, r);
        }

        @Override
        public void render(GraphicsContext gc) {
            super.render(gc);
            gc.setFill(SNOW);
            gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }

    static class SnowBrick extends Brick {
        SnowBrick(int c, int r) {
            super(c, r);
        }

        @Override
        public void render(GraphicsContext gc) {
            super.render(gc);
            gc.setFill(SNOW);
            gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }

    static class SnowGrass extends Grass {
        SnowGrass(int c, int r) {
            super(c, r);
        }

        @Override
        public void render(GraphicsContext gc) {
            super.render(gc);
            gc.setFill(Color.rgb(235, 245, 255, 0.90));
            gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }
}
