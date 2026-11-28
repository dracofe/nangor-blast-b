package nangorblast.common;

/**
 * Shared interface for entities that can receive damage (referenced by Enemy in integrated UML).
 */
public interface Damageable {
    void takeDamage(int amount);

    boolean isAlive();
}
