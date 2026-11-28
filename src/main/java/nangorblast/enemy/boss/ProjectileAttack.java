package nangorblast.enemy.boss;

import nangorblast.common.Position;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Attack made of projectiles that reach the end of their path when the attack ends */
public class ProjectileAttack extends BossAttack {
    private List<Projectile> projectiles;
    private double duration;
    private double elapsed;

    public ProjectileAttack(AttackPattern p, List<Projectile> projectiles, double duration) {
        super(p, duration);
        this.projectiles = new ArrayList<Projectile>(projectiles);
        this.duration = duration;
        this.elapsed = 0;
    }

    @Override
    protected void onActiveTick(double dt) {
        elapsed = elapsed + dt;
        for (Projectile p : projectiles) {
            int wanted;
            if (duration <= 0) {
                wanted = p.getTotalSteps();
            } else {
                wanted = (int) Math.floor(elapsed * p.getTotalSteps() / duration + 1e-9);
            }
            while (p.getStepsTaken() < wanted && !p.isStopped()) {
                p.advance();
            }
        }
    }

    @Override
    public Set<Position> getWarningTiles() {
        Set<Position> result = new HashSet<Position>();
        if (isWarning()) {
            for (Projectile p : projectiles) {
                result.addAll(p.getAllTiles());
            }
        }
        return result;
    }

    @Override
    public Set<Position> getActiveTiles() {
        Set<Position> result = new HashSet<Position>();
        if (isActive()) {
            for (Projectile p : projectiles) {
                result.add(p.getPosition());
            }
        }
        return result;
    }

    public List<Projectile> getProjectiles() {
        return new ArrayList<Projectile>(projectiles);
    }
}
