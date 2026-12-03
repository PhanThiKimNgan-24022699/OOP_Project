package group6.oop.bomberman.model;   // giữ nguyên dòng package đang có trong file

import group6.oop.bomberman.component.StaticObj;   // giữ nguyên import đang có
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;

public class Portal extends StaticObj {
    private boolean open = false;

    public Portal(int col, int row) {
        super(col, row);
        color = Color.MEDIUMPURPLE;
    }

    @Override
    public boolean isPassable() {
        return true;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    @Override
    public void render(GraphicsContext gc) {
        Image ground = load("grass.png");
        if (ground != null) {
            gc.drawImage(ground, x, y, TILE_SIZE, TILE_SIZE);
        } else {
            gc.setFill(Color.web("#7cc637"));
            gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }

        double cx = x + TILE_SIZE / 2.0;
        double cy = y + TILE_SIZE / 2.0;
        double t = System.currentTimeMillis() / 1000.0;

        if (open) {
            double glow = 13 + 2 * Math.sin(t * 4);
            gc.setFill(Color.rgb(160, 90, 255, 0.35));
            gc.fillOval(cx - glow, cy - glow, glow * 2, glow * 2);

            gc.setFill(Color.web("#2b0a5e"));
            gc.fillOval(cx - 10, cy - 10, 20, 20);

            double angle = (t * 180) % 360;
            gc.setStroke(Color.web("#d8bfff"));
            gc.setLineWidth(2.5);
            gc.strokeArc(cx - 8, cy - 8, 16, 16, angle, 120, ArcType.OPEN);
            gc.strokeArc(cx - 8, cy - 8, 16, 16, angle + 180, 120, ArcType.OPEN);

            gc.setStroke(Color.web("#8a4dff"));
            gc.setLineWidth(2);
            gc.strokeOval(cx - 11, cy - 11, 22, 22);
        } else {
            gc.setFill(Color.web("#3a3a3a"));
            gc.fillOval(cx - 10, cy - 10, 20, 20);
            gc.setStroke(Color.web("#777777"));
            gc.setLineWidth(2);
            gc.strokeOval(cx - 11, cy - 11, 22, 22);
        }
    }
}
