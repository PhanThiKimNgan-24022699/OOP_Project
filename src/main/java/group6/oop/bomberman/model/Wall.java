package group6.oop.bomberman.model;

import group6.oop.bomberman.component.StaticObj;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Wall extends StaticObj {
    public Wall(int col, int row) {
        super(col, row);
        color = Color.DIMGRAY;
    }
    @Override
    public boolean isPassable() { return false; }
    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#3a414c"));
        gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);

        gc.setFill(Color.web("#6b7684"));
        gc.fillRoundRect(x + 1, y + 1, TILE_SIZE - 2, TILE_SIZE - 4, 8, 8);

        gc.setFill(Color.web("#8a95a3"));
        gc.fillRoundRect(x + 3, y + 3, TILE_SIZE - 6, 6, 6, 6);
    }
}
