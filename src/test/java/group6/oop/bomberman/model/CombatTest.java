package group6.oop.bomberman.model;

import group6.oop.bomberman.module.map.Map;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CombatTest {

    @BeforeAll
    static void startJavaFX() {
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException ignored) {
        }
    }

    @Test
    void flameTrungEnemy_enemyBiTieuDietVaCong100Diem() {
        Map map = new Map();
        map.loadMap("/levels/test_open_map.txt");

        Player player = new Player(1, 1);
        map.setPlayer(player);

        Bot enemy = new Bot(4, 3, map);
        map.addObject(enemy);
        map.addObject(new Flame(4, 3));

        map.update();

        assertTrue(enemy.isRemoved());
        assertEquals(100, map.getScore());
        assertEquals(0, map.countEnemies());
    }

    @Test
    void flameKhongTrungEnemy_oKeBenEnemyVanSong() {
        Map map = new Map();
        map.loadMap("/levels/test_open_map.txt");

        Player player = new Player(1, 1);
        map.setPlayer(player);

        Bot enemy = new Bot(5, 3, map);
        map.addObject(enemy);
        map.addObject(new Flame(4, 3));

        map.update();

        assertFalse(enemy.isRemoved());
        assertEquals(0, map.getScore());
    }

    @Test
    void flameTrungPlayer_playerBiTruMotMau() {
        Map map = new Map();
        map.loadMap("/levels/test_open_map.txt");

        Player player = new Player(4, 3);
        map.setPlayer(player);
        map.addObject(new Flame(4, 3));

        map.update();

        assertEquals(2, player.getHealth());
    }
}
