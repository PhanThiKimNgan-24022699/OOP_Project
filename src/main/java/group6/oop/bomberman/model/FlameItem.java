package group6.oop.bomberman.model;

import javafx.scene.paint.Color;

public class FlameItem extends Item {
    public FlameItem(int col, int row) {
        super(col, row);
        color = Color.ORANGERED;
        label = "F";
    }
    @Override
    public void applyEffect(Player p) {
        p.increaseFlameRange();
    }
}
