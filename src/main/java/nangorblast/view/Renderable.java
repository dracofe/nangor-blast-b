package nangorblast.view;

/**
 * Kontrak untuk apa pun yang digambar di map (Player, Enemy, Bomb, Explosion, Power-Up).
 * Person 1/2/3/5: cukup implementasikan interface ini pada entity masing-masing.
 */
public interface Renderable {
    int PRIORITY_POWERUP = 10;
    int PRIORITY_BOMB = 20;
    int PRIORITY_ENEMY = 30;
    int PRIORITY_PLAYER = 40;
    int PRIORITY_EXPLOSION = 50;

    int getX();

    int getY();

    char getSymbol();

    /** Prioritas tampil bila beberapa objek berada di tile yang sama; nilai tinggi tampil di atas. */
    default int getRenderPriority() {
        return 0;
    }
}
