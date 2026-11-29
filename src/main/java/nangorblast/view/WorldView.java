package nangorblast.view;

import java.util.List;

/**
 * Pandangan "baca-saja" atas dunia permainan untuk keperluan tampilan dan pemeriksaan menang/kalah.
 * Dipisahkan dari GameContext (milik Person 5) agar GameContext tidak perlu diubah:
 * Person 5 cukup membuat satu kelas adapter yang membaca Player, GameMap, dan daftar entity.
 */
public interface WorldView {
    /** Sisa nyawa Player (dibaca dari Player milik Person 1). */
    int playerLives();

    /** True jika Player sedang berada di tile EXIT (pintu keluar). */
    boolean playerAtExit();

    int mapWidth();

    int mapHeight();

    /** Simbol tile dasar di (x, y): dinding, kosong, air, pintu keluar, dan seterusnya. */
    char baseTile(int x, int y);

    /** Semua benda yang digambar di atas tile (Player, Enemy, Bomb, Explosion, Power-Up, Boss). */
    List<Renderable> renderables();

    /** Info tambahan di HUD, misalnya jumlah bomb atau tipe bomb terpilih. */
    default List<String> hudExtras() {
        return List.of();
    }
}
