package group6.oop.bomberman.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử bảng xếp hạng.
 * Dùng file riêng "test_scores.txt" để không làm hỏng điểm thật trong "scores.txt".
 */
class LeaderboardTest {

    private static final String TEST_FILE = "test_scores.txt";
    private Leaderboard board;

    // Chạy TRƯỚC mỗi test: xoá file cũ để test nào cũng bắt đầu từ bảng trống
    @BeforeEach
    void setUp() {
        new File(TEST_FILE).delete();
        board = new Leaderboard(TEST_FILE);
    }

    // Chạy SAU mỗi test: dọn file test đi
    @AfterEach
    void tearDown() {
        new File(TEST_FILE).delete();
    }

    @Test
    void bangTrong_khongCoAi_diemCaoNhatLa0() {
        assertTrue(board.getEntries().isEmpty());
        assertEquals(0, board.getTopScore());
    }

    @Test
    void themDiem_sapXepTuCaoDenThap() {
        board.addScore("An", 100, 1);
        board.addScore("Binh", 300, 2);
        board.addScore("Chi", 200, 1);

        ArrayList<ScoreEntry> list = board.getEntries();
        assertEquals("Binh", list.get(0).getName());
        assertEquals("Chi", list.get(1).getName());
        assertEquals("An", list.get(2).getName());
        assertEquals(300, board.getTopScore());
    }

    @Test
    void trungTen_giuDiemCaoHon_khongTaoDongMoi() {
        board.addScore("An", 100, 1);
        board.addScore("an", 300, 2);   // khác hoa thường vẫn tính là cùng tên
        board.addScore("AN", 50, 1);    // điểm thấp hơn: không được ghi đè

        ArrayList<ScoreEntry> list = board.getEntries();
        assertEquals(1, list.size());
        assertEquals(300, list.get(0).getScore());
        assertEquals(2, list.get(0).getLevel());
    }

    @Test
    void tenRongHoacNull_thanhNoName() {
        board.addScore("   ", 100, 1);
        board.addScore(null, 50, 1);    // cũng là NoName nên chỉ giữ 100

        ArrayList<ScoreEntry> list = board.getEntries();
        assertEquals(1, list.size());
        assertEquals("NoName", list.get(0).getName());
        assertEquals(100, list.get(0).getScore());
    }

    @Test
    void tenCoDauCach_doiThanhGachDuoi() {
        // File lưu theo dạng "ten diem man", tên có dấu cách sẽ làm đọc sai
        board.addScore("Van Anh", 100, 1);
        assertEquals("Van_Anh", board.getEntries().get(0).getName());
    }

    @Test
    void chiGiuToiDa10Nguoi_boNguoiThapNhat() {
        for (int i = 1; i <= 12; i++) {
            board.addScore("Nguoi" + i, i * 10, 1);   // điểm 10, 20, ..., 120
        }
        ArrayList<ScoreEntry> list = board.getEntries();
        assertEquals(10, list.size());
        assertEquals(120, list.get(0).getScore());   // cao nhất đứng đầu
        assertEquals(30, list.get(9).getScore());    // 10 và 20 bị loại
    }

    @Test
    void luuXuongFile_mocLaiVanCon() {
        board.addScore("An", 100, 1);

        Leaderboard moLai = new Leaderboard(TEST_FILE);   // giống tắt game rồi mở lại
        assertEquals(1, moLai.getEntries().size());
        assertEquals(100, moLai.getTopScore());
    }

    @Test
    void fileDiemBiHong_khongBiLoi() throws Exception {
        PrintWriter w = new PrintWriter(TEST_FILE);
        w.println("abc xyz 123");   // dòng sai định dạng
        w.close();

        assertDoesNotThrow(() -> board.getEntries());
        assertTrue(board.getEntries().isEmpty());
    }
}
