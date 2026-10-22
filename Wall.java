package group6.oop.bomberman;

import javafx.scene.paint.Color;
public class Wall extends StaticObj {
    public Wall(int col, int row) {
        super(col, row);
        color = Color.DIMGRAY;
    }
    @Override
    public boolean isPassable() { return false; }
}