package group6.oop.bomberman.model;

import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử hiệu ứng của từng vật phẩm lên người chơi.
 * Đây cũng là ví dụ đa hình: cùng gọi applyEffect nhưng mỗi vật phẩm làm một việc khác.
 */
class ItemTest {

    @BeforeAll
    static void startJavaFX() {
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException e) {
            // JavaFX đã bật rồi
        }
    }

    @Test
    void tim_hoiMau_nhungKhongVuotQua3() {
        Player p = new Player(1, 1);
        p.takeDamage();                          // 3 -> 2
        assertEquals(2, p.getHealth());

        new HeartItem(0, 0).applyEffect(p);      // 2 -> 3
        assertEquals(3, p.getHealth());

        new HeartItem(0, 0).applyEffect(p);      // đã đầy: vẫn 3
        assertEquals(3, p.getHealth());
    }

    @Test
    void khien_chanMotLanTrungDon() {
        Player p = new Player(1, 1);
        new ShieldItem(0, 0).applyEffect(p);
        assertTrue(p.hasShield());

        p.takeDamage();                          // khiên chịu thay
        assertEquals(3, p.getHealth());
        assertFalse(p.hasShield());              // khiên đã vỡ
    }

    @Test
    void giay_cho3LuotNhay_congDon() {
        Player p = new Player(1, 1);
        new JumpItem(0, 0).applyEffect(p);
        assertEquals(3, p.getJumpCharges());

        new JumpItem(0, 0).applyEffect(p);
        assertEquals(6, p.getJumpCharges());

        p.useJump();
        assertEquals(5, p.getJumpCharges());
    }

    @Test
    void bom_tangSoBomDatDuoc() {
        Player p = new Player(1, 1);
        int truoc = p.getBombCount();
        new BombItem(0, 0).applyEffect(p);
        assertEquals(truoc + 1, p.getBombCount());
    }
}
