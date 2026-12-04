package nangorblast.enemy;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.GameMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class Altair extends BossEnemy {
    public static final int MAX_HP = 4;
    public static final int SCORE_VALUE = 250;

    public Altair(Position position) {
        super("ALTAIR", position, MAX_HP, SCORE_VALUE);
    }

    @Override
    protected AttackPlan chooseNextAttack(GameMap map, Position playerPos, int previousIndex) {
        // F05.3.6: Vega Beam is replaced by X-Beam once Altair enters Phase 2 (HP <= 2).
        if (getCurrentPhase() == 2) {
            return xBeam(map, playerPos);
        }
        int picked = pickNonRepeatingIndex(List.of(0, 1), previousIndex);
        return picked == 0 ? vegaBeam(map, playerPos) : xBeam(map, playerPos);
    }

    private AttackPlan vegaBeam(GameMap map, Position playerPos) {
        boolean horizontal = ThreadLocalRandom.current().nextBoolean();
        Set<Position> targets = new HashSet<>();
        if (horizontal) {
            for (int c = 1; c < GameMap.WIDTH - 1; c++) {
                Position p = new Position(playerPos.row(), c);
                if (!map.stopsExplosion(p) && !p.equals(getPosition())) {
                    targets.add(p);
                }
            }
        } else {
            for (int r = 1; r < GameMap.HEIGHT - 1; r++) {
                Position p = new Position(r, playerPos.col());
                if (!map.stopsExplosion(p) && !p.equals(getPosition())) {
                    targets.add(p);
                }
            }
        }
        return new AttackPlan(0, 1.0, targets);
    }

    private AttackPlan xBeam(GameMap map, Position playerPos) {
        Set<Position> targets = new HashSet<>();
        if (!map.stopsExplosion(playerPos) && !playerPos.equals(getPosition())) {
            targets.add(playerPos);
        }
        // F05.3.6: X-Beam forms a '+' cross centered on the player and stops at blocks in each direction.
        for (Direction dir : Direction.values()) {
            Position cur = playerPos.move(dir);
            while (!map.stopsExplosion(cur)) {
                if (!cur.equals(getPosition())) {
                    targets.add(cur);
                }
                cur = cur.move(dir);
            }
        }
        return new AttackPlan(1, 1.5, targets);
    }
}
