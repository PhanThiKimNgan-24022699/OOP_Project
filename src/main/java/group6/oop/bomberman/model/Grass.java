package group6.oop.bomberman.model;

import group6.oop.bomberman.component.StaticObj;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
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

    private static final Image IMG = load("grass.png");

    @Override
    public void render(GraphicsContext gc) {
        if (IMG != null) {
            gc.drawImage(IMG, x, y, TILE_SIZE, TILE_SIZE);
            if ((getCol() + getRow()) % 2 == 0) {      // ô chẵn tối nhẹ để tạo bàn cờ
                gc.setFill(Color.rgb(0, 0, 0, 0.06));
                gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
            }
            return;
        }
        if ((getCol() + getRow()) % 2 == 0) {
            gc.setFill(Color.web("#7cc63f"));
        } else {
            gc.setFill(Color.web("#6db835"));
        }
        gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);

        gc.setStroke(Color.web("#5a9e2a"));
        gc.setLineWidth(1.5);
        int seed = getCol() * 7 + getRow() * 13;
        for (int i = 0; i < 3; i++) {
            double gx = x + 5 + (seed * (i + 3)) % 22;
            double gy = y + 8 + (seed * (i + 5)) % 18;
            gc.strokeLine(gx, gy, gx - 2, gy - 4);
            gc.strokeLine(gx, gy, gx + 2, gy - 4);
        }
    }
}
