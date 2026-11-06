package group6.oop.bomberman.model;

import group6.oop.bomberman.component.StaticObj;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Grass extends StaticObj {
    public Grass(int col, int row) {
        super(col, row);
        color = Color.FORESTGREEN;
    }

    @Override
    public boolean isPassable() {
        return true;
    }

    @Override
    public void render(GraphicsContext gc) {
        if ((getCol() + getRow()) % 2 == 0) {
            gc.setFill(Color.web("#3fa34d"));
        } else {
            gc.setFill(Color.web("#37933f"));
        }
        gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
    }
}
