package nangorblast.bomb;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.GameMap;
import nangorblast.map.Tile;
import nangorblast.map.block.Block;

import java.util.ArrayList;
import java.util.List;

public class BlastCalculator {
    private final GameMap map;

    public BlastCalculator(GameMap map) {
        this.map = map;
    }

    public Blast calculate(Bomb bomb) {
        List<Position> tiles = new ArrayList<>();
        List<Block> blocks = new ArrayList<>();
        tiles.add(bomb.getPosition());
        for (Direction direction : Direction.values()) {
            Position current = bomb.getPosition();
            for (int i = 0; i < bomb.getBlastRange(); i++) {
                current = current.move(direction);
                Tile tile = map.getTile(current);
                if (tile == null) {
                    break;
                }
                if (tile.blocksExplosion()) {
                    if (tile.hasBlock() && tile.getBlock().canBeDestroyedBy(bomb.getType())) {
                        blocks.add(tile.getBlock());
                    }
                    break;
                }
                tiles.add(current);
            }
        }
        return new Blast(tiles, blocks);
    }

    public record Blast(List<Position> tiles, List<Block> destroyedBlocks) {
    }
}
