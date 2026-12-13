package group6.oop.bomberman.model;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.module.map.Map;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OnealTest {

    @BeforeAll
    static void startJavaFX() {
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException ignored) {
        }
    }

    @Test
    void khongCoBom_onealDiTheoHuongNganNhatDenPlayer() {
        Map map = new Map();
        map.loadMap("/levels/test_open_map.txt");

        Player player = new Player(1, 3);
        map.setPlayer(player);

        OnealProbe oneal = new OnealProbe(4, 3, map);
        map.addObject(oneal);

        assertEquals(Direction.LEFT, oneal.nextDirection());
    }

    @Test
    void coBomKeBen_onealKhongDiVePhiaBom() {
        Map map = new Map();
        map.loadMap("/levels/test_open_map.txt");

        Player player = new Player(1, 3);
        map.setPlayer(player);

        OnealProbe oneal = new OnealProbe(4, 3, map);
        map.addObject(oneal);
        map.addObject(new Bomb(5, 3, map));

        Direction direction = oneal.nextDirection();

        assertNotNull(direction);
        assertNotEquals(Direction.RIGHT, direction);
    }

    @Test
    void coLuaTaiViTriOneal_onealTimHuongThoat() {
        Map map = new Map();
        map.loadMap("/levels/test_open_map.txt");

        Player player = new Player(1, 3);
        map.setPlayer(player);

        OnealProbe oneal = new OnealProbe(4, 3, map);
        map.addObject(oneal);
        map.addObject(new Flame(4, 3));

        Direction direction = oneal.nextDirection();

        assertNotNull(direction);
        assertNotEquals(Direction.RIGHT, direction);
    }

    @Test
    void biChanMotHuong_onealChonHuongDiDuocKhac() {
        Map map = createMap("/levels/test_open_map.txt");

        Player player = new Player(7, 1);
        map.setPlayer(player);

        OnealProbe oneal = new OnealProbe(1, 1, map);
        map.addObject(oneal);

        Direction direction = oneal.nextDirection();

        assertNotNull(direction);
        assertEquals(Direction.RIGHT, direction);
    }

    @Test
    void khongCoDuongDenPlayer_onealVanChonHuongDi() {
        Map map = new Map();
        map.loadMap("/levels/test_map.txt");

        Player player = new Player(7, 1);
        map.setPlayer(player);

        OnealProbe oneal = new OnealProbe(1, 1, map);
        map.addObject(oneal);

        Direction direction = oneal.nextDirection();

        assertNotNull(direction);
    }

    @Test
    void khongCoPlayer_onealSuDungCachDiChuyenMacDinh() {
        Map map = new Map();
        map.loadMap("/levels/test_open_map.txt");

        OnealProbe oneal = new OnealProbe(3, 3, map);

        assertNotNull(oneal.nextDirection());
    }

    private static class OnealProbe extends Oneal {

        OnealProbe(int col, int row, Map map) {
            super(col, row, map);
        }

        Direction nextDirection() {
            return chooseDirection();
        }
    }
    private Map createMap(String path) {
        Map map = new Map();
        map.loadMap(path);
        assertNotNull(map.getTile(1, 1), "Không tải được bản đồ kiểm thử: " + path);
        return map;
    }
}
