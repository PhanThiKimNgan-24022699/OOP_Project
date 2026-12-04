package group6.oop.bomberman.model;

import javafx.scene.paint.Color;

// Giày nhảy: cho 3 lượt nhảy qua 1 ô tường/gạch
public class JumpItem extends Item {

    public JumpItem(int col, int row) {
        super(col, row);                 // giữ nguyên dòng super cũ nếu khác
        color = Color.ORANGE;
        label = "J";
        icon = load("item_speed.png");   // vẫn dùng ảnh đôi giày cũ
    }

    @Override
    public void applyEffect(Player p) {
        p.addJumps(3);
    }
}
