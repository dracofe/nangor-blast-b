package nangorblast.engine;

import nangorblast.core.GameContext;
import nangorblast.view.WorldView;

import java.util.List;

/**
 * Satu sesi permainan yang sudah diinisialisasi. Engine hanya bergantung pada interface ini
 * (Dependency Inversion); implementasi nyata: {@link ContextSession}.
 */
public interface GameSession {
    GameContext context();

    /** Pandangan baca-saja atas dunia untuk render dan cek menang/kalah. */
    WorldView world();

    /** Enemy Loop (Person 3). Penguncian ditangani modul itu sendiri lewat Lock sesi yang sama. */
    default List<Updatable> enemyLoop() {
        return List.of();
    }

    /** Bomb and Map Loop (Person 1/2). Engine memegang lock sesi saat memanggil. */
    default List<Updatable> mapLoop() {
        return List.of();
    }

    /** Aksi pemain (Person 1). Engine memegang lock sesi saat memanggil. */
    default PlayerActionHandler playerActions() {
        return (ctx, actions) -> { };
    }

    /** True jika seluruh Normal Enemy dan Boss sudah dikalahkan (syarat WIN, F09.4). */
    boolean allEnemiesDefeated();
}
