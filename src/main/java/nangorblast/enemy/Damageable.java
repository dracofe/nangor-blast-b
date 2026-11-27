package nangorblast.enemy;

/** Something that has health and can be hurt */
public interface Damageable {

    /** Reduces health by amount */
    void takeDamage(int amount);

    /** Returns true while health is above zero */
    boolean isAlive();
}
