package group6.oop.bomberman;

import javafx.scene.paint.Color;
public class Brick extends StaticObj {
    private StaticObj hidden = null;
    public Brick(int col, int row) {
        super(col, row);
        color = Color.SADDLEBROWN;
    }
    @Override
    public boolean isPassable() { return false; }

    // Bị lửa phá
    public void destroy() {
        remove();
    }
    public void setHidden(StaticObj obj) {
        hidden = obj;
    }
    public StaticObj getHidden() {
        return hidden;
    }
}
