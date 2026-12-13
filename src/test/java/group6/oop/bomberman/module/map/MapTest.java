package group6.oop.bomberman.module.map;

import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.model.*;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử bản đồ, dùng file màn riêng trong src/test/resources/levels/test_map.txt:
 *
 *   #########
 *   #p *x# 1#     p: người chơi, *: gạch, x: gạch giấu cổng, 1: quái Balloom
 *   # ##### #
 *   #k     ##     k: gạch giấu khiên
 *   #########
 */
class MapTest {

    private Map map;

    // Các ô và vật phẩm có nạp ảnh (JavaFX Image), nên phải bật JavaFX trước
    @BeforeAll
    static void startJavaFX() {
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException e) {
            // JavaFX đã được bật từ test khác, bỏ qua
        }
    }

    @BeforeEach
    void setUp() {
        map = new Map();
        map.loadMap("/levels/test_map.txt");
    }

    // ---------- Đọc file bản đồ ----------

    @Test
    void docDungSoManSoHangSoCot() {
        assertEquals(1, map.getLevel());
        assertEquals(5, map.getRows());
        assertEquals(9, map.getCols());
        assertEquals(9 * GameObj.TILE_SIZE, map.getWidth());
        assertEquals(5 * GameObj.TILE_SIZE, map.getHeight());
    }

    @Test
    void docDungViTriNguoiChoi() {
        assertEquals(1, map.getPlayerCol());
        assertEquals(1, map.getPlayerRow());
    }

    @Test
    void docDungLoaiO() {
        assertInstanceOf(Wall.class, map.getTile(0, 0));
        assertInstanceOf(Grass.class, map.getTile(2, 1));
        assertInstanceOf(Brick.class, map.getTile(3, 1));
        assertInstanceOf(Brick.class, map.getTile(4, 1));   // cổng nằm dưới gạch
        assertInstanceOf(Brick.class, map.getTile(1, 3));   // khiên nằm dưới gạch
    }

    @Test
    void dongBiThieuKyTu_tuDongLapBangTuong() {
        map.loadMap("/levels/test_short.txt");   // dòng giữa chỉ có "#p"
        assertInstanceOf(Grass.class, map.getTile(1, 1));
        assertInstanceOf(Wall.class, map.getTile(2, 1));
        assertInstanceOf(Wall.class, map.getTile(4, 1));
    }

    @Test
    void fileKhongTonTai_khongBiLoi() {
        assertDoesNotThrow(() -> new Map().loadMap("/levels/khong_co_file_nay.txt"));
    }

    @Test
    void man2_dungBoOSaMac() {
        // Abstract Factory: màn 2 dùng DesertTheme, tường là lớp con của Wall chứ không phải Wall thường
        map.loadMap("/levels/test_level2.txt");
        StaticObj wall = map.getTile(0, 0);
        assertInstanceOf(Wall.class, wall);
        assertNotEquals(Wall.class, wall.getClass());
    }

    // ---------- Va chạm ----------

    @Test
    void tuongVaGachChan_coKhongChan() {
        assertTrue(map.isBlocked(0, 0));    // tường
        assertTrue(map.isBlocked(3, 1));    // gạch
        assertFalse(map.isBlocked(2, 1));   // cỏ
        assertFalse(map.isBlocked(1, 1));   // ô người chơi đứng là cỏ
    }

    @Test
    void oNgoaiBanDo_luonBiChan() {
        assertTrue(map.isBlocked(-1, 0));
        assertTrue(map.isBlocked(0, -1));
        assertTrue(map.isBlocked(9, 0));    // cột 9 vượt quá (chỉ có 0..8)
        assertTrue(map.isBlocked(0, 5));
        assertNull(map.getTile(99, 99));
    }

    @Test
    void canMoveTo_kiemTraCa4Goc() {
        int t = GameObj.TILE_SIZE;
        assertTrue(map.canMoveTo(2 * t, 1 * t));          // đứng gọn trong ô cỏ
        assertFalse(map.canMoveTo(2 * t + 1, 1 * t));     // lấn 1px sang ô gạch bên phải
        assertFalse(map.canMoveTo(0, 0));                 // ô tường
    }

    // ---------- Phá gạch ----------

    @Test
    void phaGachThuong_thanhCo_cong10Diem() {
        map.destroyBrick(3, 1);
        assertInstanceOf(Grass.class, map.getTile(3, 1));
        assertFalse(map.isBlocked(3, 1));
        assertEquals(10, map.getScore());
    }

    @Test
    void phaGachGiauCong_loRaCong() {
        map.destroyBrick(4, 1);
        assertInstanceOf(Portal.class, map.getTile(4, 1));
    }

    @Test
    void phaGachGiauKhien_loRaKhien() {
        map.destroyBrick(1, 3);
        assertInstanceOf(ShieldItem.class, map.getTile(1, 3));
    }

    @Test
    void phaTuongHoacNgoaiBanDo_khongCoGiXayRa() {
        map.destroyBrick(0, 0);                              // tường không phá được
        assertInstanceOf(Wall.class, map.getTile(0, 0));
        assertDoesNotThrow(() -> map.destroyBrick(-1, 50));  // ngoài bản đồ
        assertEquals(0, map.getScore());
    }

    // ---------- Cổng và quái ----------

    @Test
    void conQuai_congDong_hetQuai_congMo() {
        assertEquals(1, map.countEnemies());
        assertFalse(map.isPortalOpen());

        for (GameObj obj : map.getObjects()) {
            if (obj instanceof Enemy) {
                obj.remove();    // giả lập quái bị tiêu diệt
            }
        }
        assertEquals(0, map.countEnemies());
        assertTrue(map.isPortalOpen());
    }

    // ---------- Nhặt vật phẩm ----------

    @Test
    void dungLenKhien_nhatDuoc_oThanhCo_cong50Diem() {
        map.destroyBrick(1, 3);                 // +10 điểm, lộ khiên
        Player player = new Player(1, 3);
        map.setPlayer(player);

        map.update();                           // update gọi checkItemPickup

        assertTrue(player.hasShield());
        assertInstanceOf(Grass.class, map.getTile(1, 3));
        assertFalse(map.getTile(1, 3) instanceof Item);
        assertEquals(60, map.getScore());       // 10 phá gạch + 50 nhặt đồ
    }
}
