package group6.oop.bomberman.model;

import group6.oop.bomberman.module.map.Map;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class BombTest {

    @BeforeAll
    static void startJavaFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
        }
    }

    @Test
    void bomNoSauHaiGiay_vaTaoLuaTaiTamBom() throws InterruptedException {
        Map map = createMap("/levels/test_open_map.txt");

        Bomb bomb = new Bomb(3, 3, map);
        map.addObject(bomb);

        bomb.update();
        assertFalse(bomb.isRemoved());

        Thread.sleep(2100);
        bomb.update();

        assertTrue(bomb.isRemoved());

        assertTrue(map.getObjects().stream()
                .anyMatch(o -> o instanceof Flame
                        && o.getCol() == 3
                        && o.getRow() == 3));
    }

    @Test
    void noBom_taoLuaBonHuongTrongOThongThoang() throws InterruptedException {
        Map map = createMap("/levels/test_open_map.txt");

        Bomb bomb = new Bomb(4, 3, map);
        map.addObject(bomb);

        Thread.sleep(2100);
        bomb.update();

        Set<String> flameCells = map.getObjects().stream()
                .filter(Flame.class::isInstance)
                .map(o -> o.getCol() + "," + o.getRow())
                .collect(Collectors.toSet());

        assertTrue(flameCells.contains("4,3"));
        assertTrue(flameCells.contains("4,2"));
        assertTrue(flameCells.contains("4,4"));
        assertTrue(flameCells.contains("3,3"));
        assertTrue(flameCells.contains("5,3"));
    }

    @Test
    void tuongChanLua_khongTaoFlameXuyenQuaTuong() throws InterruptedException {
        Map map = createMap("/levels/test_map.txt");

        Bomb bomb = new Bomb(3, 1, map);
        map.addObject(bomb);

        Thread.sleep(2100);
        bomb.update();

        assertFalse(map.getObjects().stream()
                .anyMatch(o -> o instanceof Flame
                        && o.getCol() == 3
                        && o.getRow() == 0));

        assertFalse(map.getObjects().stream()
                .anyMatch(o -> o instanceof Flame
                        && o.getCol() == 3
                        && o.getRow() == 2));
    }

    @Test
    void gachChanLua_vaBiPhaKhiBomNo() throws InterruptedException {
        Map map = createMap("/levels/test_map.txt");

        Bomb bomb = new Bomb(3, 1, map);
        map.addObject(bomb);

        Thread.sleep(2100);
        bomb.update();

        assertTrue(map.getTile(4, 1) instanceof Portal);

        assertTrue(map.getObjects().stream()
                .anyMatch(o -> o instanceof Flame
                        && o.getCol() == 4
                        && o.getRow() == 1));

        assertFalse(map.getObjects().stream()
                .anyMatch(o -> o instanceof Flame
                        && o.getCol() == 5
                        && o.getRow() == 1));
    }

    private Map createMap(String path) {
        Map map = new Map();
        map.loadMap(path);

        assertNotNull(
                map.getTile(1, 1),
                "Không tải được bản đồ kiểm thử: " + path
        );

        return map;
    }
}