package nangorblast.engine;

import nangorblast.core.GameContext;

/** STUB (owner: Person 4). Keeps the running score. Replace with the real implementation. */
public class ScoreManager {
    private int score;

    public void addScore(GameContext ctx, int amount) {
        if (amount > 0) {
            score += amount;
        }
    }

    public int getScore() {
        return score;
    }
}
