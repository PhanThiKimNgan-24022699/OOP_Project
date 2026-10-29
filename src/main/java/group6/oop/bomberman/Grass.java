package group6.oop.bomberman;

import javafx.scene.paint.Color;
public class Grass extends StaticObj {
    public Grass(int col, int row) {
        super(col, row);
        color = Color.FORESTGREEN;
    }
    @Override
    public boolean isPassable() { return true; }
}
