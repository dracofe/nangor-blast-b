package nangorblast;

import nangorblast.common.GameInitializationException;
import nangorblast.core.GameConfig;
import nangorblast.core.GameContext;
import nangorblast.core.GameInitializer;

/**
 * Entry point. Untuk sekarang hanya menjalankan F00 dan mencetak kondisi awal,
 * supaya `make run` bisa dipakai mengecek integrasi modul.
 *
 * TODO (Person 4): ganti blok "cetak kondisi awal" dengan menu dan game loop (F09).
 * GameContext yang dikembalikan initializer sudah berisi map, player, enemy, skor, dan lock.
 */
public class Main {
    public static void main(String[] args) {
        String configPath = args.length > 0 ? args[0] : GameConfig.DEFAULT_PATH;
        GameConfig config = GameConfig.load(configPath);
        GameInitializer initializer = new GameInitializer(config);

        GameContext ctx;
        try {
            ctx = initializer.initialize();
        } catch (GameInitializationException e) {
            System.err.println("Game gagal dimulai: " + e.getMessage());
            System.exit(1);
            return;
        }

        System.out.println("Nangor Blast siap dimainkan.");
        System.out.println(ctx.getMap().renderToString());
        System.out.println("Nyawa: " + ctx.getPlayer().getLives()
                + " | Enemy: " + ctx.getEnemies().size()
                + " | Skor: " + ctx.getScoreManager().getScore());
    }
}
