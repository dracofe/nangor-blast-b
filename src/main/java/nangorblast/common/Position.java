package nangorblast.common;

import java.util.Objects;

/**
 * Represents an immutable 2D grid position on the map.
 * (x corresponds to column, y corresponds to row).
 */
public final class Position {
    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /**
     * Creates a new Position offset by the given delta.
     */
    public Position move(int dx, int dy) {
        return new Position(this.x + dx, this.y + dy);
    }

    /**
     * Creates a new Position moved one step in the given direction.
     */
    public Position move(Direction direction) {
        if (direction == null) {
            return this;
        }
        return new Position(this.x + direction.getDx(), this.y + direction.getDy());
    }

    /**
     * Calculates the Manhattan distance between this position and another.
     */
    public int manhattanDistance(Position other) {
        if (other == null) {
            return Integer.MAX_VALUE;
        }
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }

    /**
     * Checks if this position is within the specified grid bounds [0, width) x [0, height).
     */
    public boolean isWithinBounds(int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Position position = (Position) o;
        return x == position.x && y == position.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
