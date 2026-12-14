package group6.oop.bomberman.model;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.module.map.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player(1, 1);
        player.setWorld(Collections.emptyList(), 500, 500);
    }

    @Test
    void diChuyenLienTuc_lamThayDoiViTri() {
        double xBefore = player.getX();
        player.moveContinuous(Direction.RIGHT, 0.1);
        assertTrue(player.getX() > xBefore);
        assertEquals(Direction.RIGHT, player.getDirection());
    }

    @Test
    void khongDiChuyenKhiDeltaTimeKhongHopLe() {
        double xBefore = player.getX();
        double yBefore = player.getY();

        player.moveContinuous(Direction.RIGHT, 0);
        player.moveContinuous(Direction.LEFT, -1);

        assertEquals(xBefore, player.getX());
        assertEquals(yBefore, player.getY());
    }

    @Test
    void nhanSatThuong_khiKhongCoKhien_seGiamMau() {
        player.takeDamage();
        assertEquals(2, player.getHealth());
        assertFalse(player.isDead());
    }

    @Test
    void nhanSatThuongKhiCoKhien_khongGiamMau() {
        player.giveShield();
        player.takeDamage();

        assertEquals(3, player.getHealth());
        assertFalse(player.hasShield());
    }

    @Test
    void nhayChiTieuHaoLuotKhiConLuot() {
        player.addJumps(2);
        player.useJump();
        assertEquals(1, player.getJumpCharges());

        player.useJump();
        player.useJump();
        assertEquals(0, player.getJumpCharges());
    }

    @Test
    void nhatThemMau_khongVuotQuaBa() {
        player.increaseHealth();
        assertEquals(3, player.getHealth());
        player.takeDamage();
        player.increaseHealth();
        assertEquals(3, player.getHealth());
    }
}
