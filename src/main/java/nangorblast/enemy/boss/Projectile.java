package nangorblast.enemy.boss;

import nangorblast.common.Position;

import java.util.ArrayList;
import java.util.List;

/** A bubble that moves tile by tile along a fixed path */
public class Projectile {
    private List<Position> tiles;
    private int index;

    public Projectile(Position start, List<Position> path) {
        tiles = new ArrayList<Position>();
        tiles.add(start);
        if (path != null) {
            tiles.addAll(path);
        }
        index = 0;
    }

    public void advance() {
        if (!isStopped()) {
            index++;
        }
    }

    public Position getPosition() {
        return tiles.get(index);
    }

    public List<Position> remainingPath() {
        return new ArrayList<Position>(tiles.subList(index + 1, tiles.size()));
    }

    /** Start tile plus the whole path */
    public List<Position> getAllTiles() {
        return new ArrayList<Position>(tiles);
    }

    public int getStepsTaken() {
        return index;
    }

    public int getTotalSteps() {
        return tiles.size() - 1;
    }

    /** True when the end of the path is reached */
    public boolean isStopped() {
        return index >= tiles.size() - 1;
    }
}
