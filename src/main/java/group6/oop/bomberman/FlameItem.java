package group6.oop.bomberman;

import javafx.scene.paint.Color;

public class FlameItem extends Item {
    public FlameItem(int col, int row) {
        super(col, row);
        color = Color.ORANGERED;
        label = "F";
    }
}
