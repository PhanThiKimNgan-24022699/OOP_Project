package group6.oop.bomberman.component;

public abstract class StaticObj extends GameObj {
    public StaticObj(int col, int row) {
        super(col, row);
    }

    @Override
    public void update() {
        // Đồ vật đứng yên
    }

    // Người chơi có đi qua được ô này không
    public abstract boolean isPassable();

    protected StaticObj ground;

    public void setGround(StaticObj ground) {
        this.ground = ground;
    }
}
