package nangorblast.engine;

import nangorblast.core.GameContext;

/**
 * Aturan score F08. Menggantikan stub milik Person 4. Satu instance per sesi
 * (dibuat GameInitializer, diakses lewat {@code ctx.getScoreManager()}).
 * Thread-safe: dipanggil dari thread enemy (EnemyManager) maupun thread game loop.
 */
public class ScoreManager {
    public static final int NORMAL_ENEMY_POINTS = 100;
    public static final int BOSS_POINTS = 500;
    /** Khusus Cerberus dan Altair: 250 per boss. */
    public static final int CERBERUS_ALTAIR_POINTS = 250;
    public static final int POINTS_PER_LIFE = 100;
    public static final int POINTS_PER_SECOND = 10;

    private int total;
    private boolean winBonusApplied;

    /** Menambah score (F08.1.2). Poin 0 diabaikan; poin negatif dianggap bug pemanggil. */
    public synchronized void addScore(GameContext ctx, int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Poin tidak boleh negatif: " + points);
        }
        ctx.setScore(ctx.getScore() + points);
        total = ctx.getScore();
    }

    /**
     * Bonus nyawa dan timer, HANYA dipanggil engine saat WIN (F08.1.5). Hanya sekali per permainan.
     * @param livesLeft sisa nyawa Player saat menang
     * @return besar bonus yang ditambahkan (0 jika sudah pernah diberikan)
     */
    public synchronized int applyWinBonus(GameContext ctx, int livesLeft) {
        if (winBonusApplied) {
            return 0;
        }
        int bonus = Math.max(0, livesLeft) * POINTS_PER_LIFE
                + Math.max(0, ctx.getRemainingTime()) * POINTS_PER_SECOND;
        ctx.setScore(ctx.getScore() + bonus);
        total = ctx.getScore();
        winBonusApplied = true;
        return bonus;
    }

    /** Score kembali 0 (F08.1.1 dan F08.1.7). */
    public synchronized void reset(GameContext ctx) {
        ctx.setScore(0);
        total = 0;
        winBonusApplied = false;
    }

    /** Score terakhir yang dicatat manajer ini (kompatibel dengan signature stub lama). */
    public synchronized int getScore() {
        return total;
    }
}
