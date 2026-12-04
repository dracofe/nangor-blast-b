package nangorblast.map.block;

import nangorblast.bomb.BombType;
import nangorblast.common.Position;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpType;

import java.util.Random;

/**
 * Destructible Block (F04.2.2).
 * Can be destroyed by any bomb explosion.
 * Halts explosion on its tile without allowing explosion to spread past it.
 * Has a 30% probability of dropping a Power-Up upon destruction (F06.3),
 * and can store a guaranteed Power-Up (e.g., Remote Detonator).
 */
public class DestructibleBlock extends Block {
    public static final char SYMBOL = 'D';
    public static final double DEFAULT_POWERUP_CHANCE = 0.30;

    private PowerUp hiddenPowerUp;
    private boolean autoAssignedPowerUp;
    private double powerUpProbability;
    private final Random random;

    public DestructibleBlock(Position position) {
        this(position, null, DEFAULT_POWERUP_CHANCE, new Random());
    }

    public DestructibleBlock(Position position, PowerUp hiddenPowerUp) {
        this(position, hiddenPowerUp, DEFAULT_POWERUP_CHANCE, new Random());
    }

    public DestructibleBlock(Position position, PowerUp hiddenPowerUp, double powerUpProbability, Random random) {
        super(position);
        this.hiddenPowerUp = hiddenPowerUp;
        this.powerUpProbability = powerUpProbability;
        this.random = random != null ? random : new Random();
    }

    @Override
    public boolean canBeDestroyedBy(BombType bombType) {
        return true;
    }

    @Override
    public boolean isIndestructible() {
        return false;
    }

    @Override
    public boolean blocksMovement() {
        return isActive();
    }

    @Override
    public boolean blocksExplosion() {
        return isActive();
    }

    @Override
    public char getSymbol() {
        return SYMBOL;
    }

    public PowerUp getHiddenPowerUp() {
        return hiddenPowerUp;
    }

    public void setHiddenPowerUp(PowerUp hiddenPowerUp) {
        setHiddenPowerUp(hiddenPowerUp, false);
    }

    public void setHiddenPowerUp(PowerUp hiddenPowerUp, boolean autoAssigned) {
        this.hiddenPowerUp = hiddenPowerUp;
        this.autoAssignedPowerUp = hiddenPowerUp != null && autoAssigned;
    }

    public boolean isAutoAssignedPowerUp() {
        return autoAssignedPowerUp;
    }

    public double getPowerUpProbability() {
        return powerUpProbability;
    }

    public void setPowerUpProbability(double powerUpProbability) {
        this.powerUpProbability = powerUpProbability;
    }

    /**
     * Destroys this block and produces a PowerUp if guaranteed or rolled by chance.
     * @return the dropped PowerUp, or null if no powerup spawned.
     */
    public PowerUp destroyAndDropPowerUp() {
        if (!isActive()) {
            return null;
        }
        setActive(false);

        if (hiddenPowerUp != null) {
            hiddenPowerUp.setPosition(this.position);
            hiddenPowerUp.setActive(true);
            return hiddenPowerUp;
        }

        if (random.nextDouble() < powerUpProbability) {
            PowerUpType[] types = PowerUpType.values();
            PowerUpType selectedType = types[random.nextInt(types.length)];
            return new PowerUp(this.position, selectedType);
        }

        return null;
    }

    @Override
    public boolean damage(BombType bombType) {
        if (!isActive()) {
            return false;
        }
        setActive(false);
        return true;
    }

    @Override
    public String toString() {
        return "DestructibleBlock" + position + (hiddenPowerUp != null ? "[hasPowerUp]" : "");
    }
}
