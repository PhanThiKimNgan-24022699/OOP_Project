package group6.oop.bomberman.model;

import javafx.scene.paint.Color;

public class HeartItem extends Item {

    public HeartItem(int col, int row) {
        super(col, row);
        color = Color.CRIMSON;
        label = "H";
        icon = load("item_heart.png");
    }

    @Override
    public void applyEffect(Player p) {
        p.increaseHealth();
    }
}
