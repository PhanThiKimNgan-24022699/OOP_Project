package group6.oop.bomberman.model;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.module.map.Map;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnemyTest {

    @BeforeAll
    static void startJavaFX() {
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException ignored) {
        }
    }

    @Test
    void enemyChiChonHuongDiVaoOCoTheDiQua() {
        Map map = new Map();
        map.loadMap("/levels/test_map.txt");

        TestBot bot = new TestBot(1, 1, map);

        Direction direction = bot.nextDirection();

        assertNotNull(direction);
        assertTrue(
                direction == Direction.RIGHT
                        || direction == Direction.DOWN,
                "Enemy chỉ được chọn hướng RIGHT hoặc DOWN"
        );
    }

    @Test
    void enemyKhongChonHuongDiXuyenTuong() {
        Map map = new Map();
        map.loadMap("/levels/test_map.txt");

        TestBot bot = new TestBot(1, 1, map);

        Direction direction = bot.nextDirection();

        assertNotNull(direction);

        assertTrue(
                direction == Direction.RIGHT
                        || direction == Direction.DOWN,
                "Enemy không được chọn hướng đi xuyên tường"
        );
    }

    @Test
    void enemyBiSatThuong_seBiLoaiBoKhiHetMau() {
        Map map = new Map();
        map.loadMap("/levels/test_open_map.txt");
        TestBot bot = new TestBot(3, 3, map);

        bot.takeDamage();

        assertTrue(bot.isRemoved());
    }

    @Test
    void enemyDiChuyenTheoThoiGian_khongDichChuyenTucThoi() {
        Map map = new Map();
        map.loadMap("/levels/test_open_map.txt");

        TestBot bot = new TestBot(3, 3, map);
        map.addObject(bot);

        double xBefore = bot.getX();
        double yBefore = bot.getY();

        bot.update();

        assertEquals(xBefore, bot.getX());
        assertEquals(yBefore, bot.getY());

        sleep(40);
        bot.update();

        sleep(40);
        bot.update();

        boolean hasMoved = bot.getX() != xBefore
                || bot.getY() != yBefore;

        assertTrue(hasMoved, "Enemy phải di chuyển sau khoảng thời gian chờ");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Test bị gián đoạn");
        }
    }

    private static class TestBot extends Bot {

        TestBot(int col, int row, Map map) {
            super(col, row, map);
        }

        Direction nextDirection() {
            return chooseDirection();
        }
    }
}