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
        int vien = 4;

        gc.setFill(Color.web("#7d7d7d"));
        gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);

        gc.setFill(Color.web("#b0b0b0"));
        gc.fillRect(x, y, TILE_SIZE, vien);
        gc.fillRect(x, y, vien, TILE_SIZE);

        gc.setFill(Color.web("#4a4a4a"));
        gc.fillRect(x, y + TILE_SIZE - vien, TILE_SIZE, vien);
        gc.fillRect(x + TILE_SIZE - vien, y, vien, TILE_SIZE);
    }
}
