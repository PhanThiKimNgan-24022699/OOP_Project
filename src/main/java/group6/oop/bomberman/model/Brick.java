package group6.oop.bomberman.model;

import group6.oop.bomberman.component.StaticObj;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Brick extends StaticObj {
    private StaticObj hidden = null;

    public Brick(int col, int row) {
        super(col, row);
        color = Color.SADDLEBROWN;
    }

    @Override
    public boolean isPassable() {
        return false;
    }

    // Bị lửa phá
    public void destroy() {
        remove();
    }

    public void setHidden(StaticObj obj) {
        hidden = obj;
    }

    public StaticObj getHidden() {
        return hidden;
    }

    private static final Image IMG = load("brick.png");

    @Override
    public void render(GraphicsContext gc) {
        if (IMG != null) {
            gc.drawImage(IMG, x, y, TILE_SIZE, TILE_SIZE);
            return;                       // đã vẽ xong, bỏ qua cách vẽ cũ
        }
        int cao = TILE_SIZE / 4;

        gc.setFill(Color.web("#b5651d"));
        gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);

        gc.setStroke(Color.web("#5c3310"));
        gc.setLineWidth(2);

        for (int i = 0; i < 4; i++) {
            double tren = y + i * cao;
            gc.strokeLine(x, tren, x + TILE_SIZE, tren);
            if (i % 2 == 0) {
                gc.strokeLine(x + TILE_SIZE / 2, tren, x + TILE_SIZE / 2, tren + cao);
            } else {
                gc.strokeLine(x + TILE_SIZE / 4, tren, x + TILE_SIZE / 4, tren + cao);
                gc.strokeLine(x + TILE_SIZE * 3 / 4, tren, x + TILE_SIZE * 3 / 4, tren + cao);
            }
        }
        gc.setFill(Color.rgb(255, 255, 255, 0.25));
        gc.fillRect(x + 2, y + 1, TILE_SIZE - 4, 3);
    }
}
