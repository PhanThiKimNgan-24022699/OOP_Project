package group6.oop.bomberman.model;

import javafx.scene.paint.Color;

// Vật phẩm khiên: chặn 1 lần bị trúng quái hoặc lửa
public class ShieldItem extends Item {

    public ShieldItem(int col, int row) {
        super(col, row);
        color = Color.DEEPSKYBLUE;      // màu dự phòng nếu thiếu ảnh
        label = "K";
        icon = load("item_shield.png");
    }

    @Override
    public void applyEffect(Player p) {
        p.giveShield();
    }
}
