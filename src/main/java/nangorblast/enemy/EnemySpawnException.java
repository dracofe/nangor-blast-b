package nangorblast.enemy;

import nangorblast.common.GameException;

/** Thrown when the map does not have exactly 5 normal-enemy spawns and 1 boss spawn */
public class EnemySpawnException extends GameException {

    public EnemySpawnException(String message) {
        super(message);
    }
}
