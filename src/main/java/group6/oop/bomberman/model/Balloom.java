package group6.oop.bomberman.model;

import group6.oop.bomberman.module.map.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Balloom extends Bot {

    public Balloom(int col, int row, Map map) {
        super(col, row, map);

        this.moveInterval = 800_000_000L;
        this.moveSpeed = TILE_SIZE * 1_000_000_000.0 / moveInterval;
    }

    @Override
    public void render(GraphicsContext gc) {

        gc.setFill(Color.CRIMSON);

        gc.fillOval(
                x + 3,
                y + 3,
                TILE_SIZE - 6,
                TILE_SIZE - 6
        );

        gc.setFill(Color.WHITE);
        gc.fillOval(x + 8, y + 9, 6, 6);
        gc.fillOval(x + 19, y + 9, 6, 6);

        gc.setFill(Color.BLACK);
        gc.fillOval(x + 10, y + 11, 3, 3);
        gc.fillOval(x + 21, y + 11, 3, 3);
    }
}
