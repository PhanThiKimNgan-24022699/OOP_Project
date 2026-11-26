package group6.oop.bomberman.model;

import javafx.scene.paint.Color;

public class BombItem extends Item {
    public BombItem(int col, int row) {
        super(col, row);
        color = Color.BLACK;
        label = "B";
    }
    @Override
    public void applyEffect(Player p) {
        p.increaseBombCount();
    }
}
