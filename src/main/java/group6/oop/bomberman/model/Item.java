package group6.oop.bomberman.model;

import group6.oop.bomberman.component.StaticObj;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public abstract class Item extends StaticObj {
    protected String label = "?";

    public Item(int col, int row) {
        super(col, row);
    }
    public abstract void applyEffect(Player p);
    @Override
    public boolean isPassable() {
        return true;
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#3fa34d"));
        gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);

        gc.setFill(color);
        gc.fillOval(x + 4, y + 4, TILE_SIZE - 8, TILE_SIZE - 8);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 16));
        gc.fillText(label, x + 11, y + 22);
    }
}

