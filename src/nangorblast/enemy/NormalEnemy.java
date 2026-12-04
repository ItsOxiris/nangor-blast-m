package nangorblast.enemy;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.GameMap;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class NormalEnemy extends Enemy {
    public static final int SCORE_VALUE = 100;
    private static final int CHASE_RADIUS = 3;

    private final Position patrolAnchor;
    private final boolean chaser;
    private double stepTimer = 0.0;

    public NormalEnemy(Position spawnPos, boolean chaser) {
        super(spawnPos, 1, chaser ? 2.1 : 1.7, SCORE_VALUE);
        this.patrolAnchor = spawnPos;
        this.chaser = chaser;
        setDirection(chaser ? Direction.LEFT : Direction.RIGHT);
    }

    public boolean isChaser() {
        return chaser;
    }

    @Override
    public synchronized void takeDamage(int damage) {
        if (!isActive() || damage <= 0) {
            return;
        }
        setHealth(Math.max(0, getHealth() - damage));
        if (getHealth() == 0) {
            deactivate();
        }
    }

    @Override
    public void update(double dt, GameMap map, Position playerPos, Predicate<Position> blockedTile) {
        if (!isActive()) {
            return;
        }
        stepTimer += dt;
        double interval = 1.0 / getSpeed();
        if (stepTimer < interval) {
            return;
        }
        stepTimer -= interval;

        if (chaser && getPosition().distanceTo(playerPos) <= CHASE_RADIUS) {
            stepToward(playerPos, map, blockedTile);
        } else if (chaser && getPosition().distanceTo(patrolAnchor) > 2) {
            stepToward(patrolAnchor, map, blockedTile);
        } else {
            patrolStep(map, blockedTile);
        }
    }

    private void stepToward(Position target, GameMap map, Predicate<Position> blockedTile) {
        Stream.of(Direction.values())
                .filter(d -> canEnter(getPosition().move(d), map, blockedTile))
                .min(Comparator.comparingInt(d -> getPosition().move(d).distanceTo(target)))
                .ifPresent(dir -> {
                    setDirection(dir);
                    setPosition(getPosition().move(dir));
                });
    }

    private void patrolStep(GameMap map, Predicate<Position> blockedTile) {
        Direction dir = getDirection();
        Position forward = getPosition().move(dir);
        if (canEnter(forward, map, blockedTile)) {
            setPosition(forward);
            return;
        }
        Direction reverse = dir.opposite();
        Position back = getPosition().move(reverse);
        if (canEnter(back, map, blockedTile)) {
            setDirection(reverse);
            setPosition(back);
            return;
        }
        for (Direction alt : Direction.values()) {
            Position candidate = getPosition().move(alt);
            if (canEnter(candidate, map, blockedTile)) {
                setDirection(alt);
                setPosition(candidate);
                return;
            }
        }
    }

    private static boolean canEnter(Position pos, GameMap map, Predicate<Position> blockedTile) {
        return map.isWalkable(pos) && !blockedTile.test(pos);
    }
}
