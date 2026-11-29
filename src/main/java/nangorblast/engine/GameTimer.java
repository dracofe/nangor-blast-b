package nangorblast.engine;

import nangorblast.core.GameContext;

/**
 * Timer permainan (default 300 detik). Hanya berkurang ketika update() dipanggil,
 * dan engine hanya memanggilnya saat PLAYING, sehingga PAUSED otomatis menghentikan timer (F09.5).
 */
public class GameTimer implements Updatable {
    private final int limitSeconds;
    private double remaining;

    public GameTimer(int limitSeconds) {
        if (limitSeconds <= 0) {
            throw new IllegalArgumentException("limitSeconds harus > 0");
        }
        this.limitSeconds = limitSeconds;
        this.remaining = limitSeconds;
    }

    public synchronized void reset(GameContext ctx) {
        remaining = limitSeconds;
        ctx.setRemainingTime(limitSeconds);
    }

    @Override
    public synchronized void update(GameContext ctx, double deltaSeconds) {
        if (deltaSeconds < 0) {
            throw new IllegalArgumentException("deltaSeconds negatif");
        }
        if (remaining <= 0) {
            return;
        }
        remaining = Math.max(0, remaining - deltaSeconds);
        // dibulatkan ke atas: "00:01" tampil sampai benar-benar habis
        ctx.setRemainingTime((int) Math.ceil(remaining));
    }

    public boolean isExpired(GameContext ctx) {
        return ctx.getRemainingTime() <= 0;
    }

    public synchronized double getRemainingSeconds() {
        return remaining;
    }

    public int getLimitSeconds() {
        return limitSeconds;
    }
}
