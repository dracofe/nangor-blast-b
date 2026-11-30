package nangorblast.player;

import nangorblast.common.CollisionChecker;
import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.enemy.EnemyCollisionChecker;
import nangorblast.map.GameMap;

public class ContextGameWorld implements GameWorld {
    private final GameMap map;
    private final CollisionChecker collision;

    public ContextGameWorld(GameContext ctx) {
        this.map = ctx.getMap();
        this.collision = EnemyCollisionChecker.of(ctx);
    }

    @Override
    public boolean isInBounds(Position position) {
        return collision.isInBounds(position);
    }

    @Override
    public boolean isWalkable(Position position) {
        return collision.isWalkable(position);
    }

    @Override
    public double speedModifier(Position position) {
        return map.getEnvironmentManager().getSpeedModifier(map.getTile(position));
    }

    @Override
    public void onPlayerMoved(Position from, Position to) {
        map.onPlayerMove(from, to);
    }

    @Override
    public void onPlayerRespawned(Position from, Position to) {
        map.getTile(from).setHasPlayer(false);
        map.getTile(to).setHasPlayer(true);
        map.getEnvironmentManager().update();
    }
}
