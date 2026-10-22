package group6.oop.bomberman;

import javafx.scene.paint.Color;
public class Portal extends StaticObj {
    public Portal(int col, int row) {
        super(col, row);
        color = Color.MEDIUMPURPLE;
    }
    @Override
    public boolean isPassable() { return true; }
}