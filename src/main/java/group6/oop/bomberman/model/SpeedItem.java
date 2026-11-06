package group6.oop.bomberman.model;

import javafx.scene.paint.Color;

public class SpeedItem extends Item {
    public SpeedItem(int col, int row) {
        super(col, row);
        color = Color.DODGERBLUE;
        label = "S";
    }
}
