package nangorblast.player;

import nangorblast.common.Entity;
import nangorblast.common.Position;

/** STUB (owner: Person 1). Replace with the real implementation. */
public class Player extends Entity {
    private int lives;

    public Player(Position position, int lives) {
        super(position);
        this.lives = lives;
    }

    /** Loses one life */
    public void takeDamage() {
        if (lives > 0) {
            lives--;
        }
        if (lives == 0) {
            setActive(false);
        }
    }

    public int getLives() {
        return lives;
    }
}
