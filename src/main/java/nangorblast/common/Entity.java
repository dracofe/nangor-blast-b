package nangorblast.common;

/**
 * Placeholder/adapter base class for Person 3 / Person 5 references to {@code Entity}.
 * Extends Person 2's {@link GameEntity} without modifying {@code GameEntity} itself.
 */
public abstract class Entity extends GameEntity {
    public Entity(Position position) {
        super(position);
    }
}
