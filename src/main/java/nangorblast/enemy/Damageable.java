package nangorblast.enemy;

/** Something that has health and can take damage */
public interface Damageable {

    void takeDamage(int amount);

    boolean isAlive();
}
