package nangorblast.enemy;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.GameMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

public abstract class BossEnemy extends Enemy {
    private static final double WARNING_DURATION = 1.0;
    private static final double COOLDOWN_DURATION = 5.0;
    private static final double VULNERABLE_WINDOW = 4.0;

    private enum PhaseState {
        COOLDOWN,
        WARNING,
        ATTACKING
    }

    private final String name;
    private final int maxHealth;
    private volatile int currentPhase = 1;
    private volatile boolean vulnerable = false;
    private volatile Set<Position> warningTiles = Set.of();
    private volatile Set<Position> activeAttackTiles = Set.of();
    private PhaseState state = PhaseState.COOLDOWN;
    private double stateTimer = 2.0;
    private double currentAttackDuration = 1.0;
    private int lastAttackIndex = -1;
    private boolean canEnterVulnerableAfterAttack = false;
    private boolean hitPlayerThisAttack = false;

    protected record AttackPlan(int index, double duration, Set<Position> targetTiles) {
    }

    protected BossEnemy(String name, Position position, int maxHealth, int scoreValue) {
        super(position, maxHealth, 1.0, scoreValue);
        this.name = name;
        this.maxHealth = maxHealth;
    }

    public String getName() {
        return name;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    public boolean isVulnerable() {
        return vulnerable;
    }

    public Set<Position> getWarningTiles() {
        return warningTiles;
    }

    public Set<Position> getActiveAttackTiles() {
        return activeAttackTiles;
    }

    @Override
    public synchronized void takeDamage(int damage) {
        if (!isActive() || !vulnerable || damage <= 0) {
            return;
        }
        int nextHp = Math.max(0, getHealth() - damage);
        setHealth(nextHp);
        if (nextHp <= maxHealth / 2) {
            currentPhase = 2;
        }
        if (nextHp == 0) {
            vulnerable = false;
            warningTiles = Set.of();
            activeAttackTiles = Set.of();
            deactivate();
        }
    }

    public synchronized boolean hitsPlayer(Position playerPos) {
        if (!isActive()) {
            return false;
        }
        if (getPosition().equals(playerPos)) {
            return true;
        }
        if (state == PhaseState.ATTACKING && !hitPlayerThisAttack && activeAttackTiles.contains(playerPos)) {
            hitPlayerThisAttack = true;
            return true;
        }
        return false;
    }

    @Override
    public synchronized void update(double dt, GameMap map, Position playerPos, Predicate<Position> blockedTile) {
        if (!isActive()) {
            return;
        }
        faceToward(playerPos);
        stateTimer -= dt;

        switch (state) {
            case COOLDOWN -> {
                // F05.3.1.4: vulnerable only during the first 4s of the 5s post-attack cooldown.
                vulnerable = canEnterVulnerableAfterAttack && stateTimer > (COOLDOWN_DURATION - VULNERABLE_WINDOW);
                if (stateTimer <= 0) {
                    vulnerable = false;
                    AttackPlan plan = chooseNextAttack(map, playerPos, lastAttackIndex);
                    lastAttackIndex = plan.index();
                    currentAttackDuration = plan.duration();
                    warningTiles = Set.copyOf(plan.targetTiles());
                    activeAttackTiles = Set.of();
                    state = PhaseState.WARNING;
                    stateTimer = WARNING_DURATION;
                }
            }
            case WARNING -> {
                if (stateTimer <= 0) {
                    activeAttackTiles = warningTiles;
                    warningTiles = Set.of();
                    hitPlayerThisAttack = false;
                    state = PhaseState.ATTACKING;
                    stateTimer = currentAttackDuration;
                }
            }
            case ATTACKING -> {
                if (stateTimer <= 0) {
                    activeAttackTiles = Set.of();
                    canEnterVulnerableAfterAttack = true;
                    vulnerable = true;
                    state = PhaseState.COOLDOWN;
                    stateTimer = COOLDOWN_DURATION;
                }
            }
        }
    }

    private void faceToward(Position playerPos) {
        int dr = playerPos.row() - getPosition().row();
        int dc = playerPos.col() - getPosition().col();
        if (Math.abs(dr) >= Math.abs(dc)) {
            setDirection(dr < 0 ? Direction.UP : Direction.DOWN);
        } else {
            setDirection(dc < 0 ? Direction.LEFT : Direction.RIGHT);
        }
    }

    protected int pickNonRepeatingIndex(List<Integer> candidates, int previousIndex) {
        if (candidates.size() <= 1) {
            return candidates.getFirst();
        }
        List<Integer> filtered = candidates.stream().filter(i -> i != previousIndex).toList();
        return filtered.get(ThreadLocalRandom.current().nextInt(filtered.size()));
    }

    protected abstract AttackPlan chooseNextAttack(GameMap map, Position playerPos, int previousIndex);
}
