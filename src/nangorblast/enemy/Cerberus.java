package nangorblast.enemy;

import nangorblast.common.Position;
import nangorblast.map.GameMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class Cerberus extends BossEnemy {
    public static final int MAX_HP = 4;
    public static final int SCORE_VALUE = 250;

    public Cerberus(Position position) {
        super("CERBERUS", position, MAX_HP, SCORE_VALUE);
    }

    @Override
    protected AttackPlan chooseNextAttack(GameMap map, Position playerPos, int previousIndex) {
        int picked = pickNonRepeatingIndex(List.of(0, 1), previousIndex);
        return picked == 0 ? missileBarrage(map, playerPos) : laserSweep(map, playerPos);
    }

    private AttackPlan missileBarrage(GameMap map, Position playerPos) {
        int missileCount = getCurrentPhase() == 2 ? 5 : 3;
        Set<Position> targets = new HashSet<>();
        if (map.isWalkable(playerPos) && !playerPos.equals(getPosition())) {
            targets.add(playerPos);
        }
        List<Position> candidates = new ArrayList<>();
        for (int r = 1; r < GameMap.HEIGHT - 1; r++) {
            for (int c = 1; c < GameMap.WIDTH - 1; c++) {
                Position p = new Position(r, c);
                if (map.isWalkable(p) && !p.equals(getPosition()) && !targets.contains(p)) {
                    candidates.add(p);
                }
            }
        }
        Collections.shuffle(candidates, ThreadLocalRandom.current());
        for (Position p : candidates) {
            if (targets.size() >= missileCount) {
                break;
            }
            targets.add(p);
        }
        return new AttackPlan(0, 1.0, targets);
    }

    private AttackPlan laserSweep(GameMap map, Position playerPos) {
        boolean horizontal = ThreadLocalRandom.current().nextBoolean();
        Set<Position> targets = new HashSet<>();
        int lineCount = getCurrentPhase() == 2 ? 2 : 1;

        if (horizontal) {
            addSweepRow(map, playerPos.row(), targets);
            if (lineCount == 2) {
                int secondRow = playerPos.row() + 1 < GameMap.HEIGHT - 1 ? playerPos.row() + 1 : playerPos.row() - 1;
                addSweepRow(map, secondRow, targets);
            }
        } else {
            addSweepCol(map, playerPos.col(), targets);
            if (lineCount == 2) {
                int secondCol = playerPos.col() + 1 < GameMap.WIDTH - 1 ? playerPos.col() + 1 : playerPos.col() - 1;
                addSweepCol(map, secondCol, targets);
            }
        }
        return new AttackPlan(1, 1.0, targets);
    }

    private void addSweepRow(GameMap map, int row, Set<Position> targets) {
        for (int c = 1; c < GameMap.WIDTH - 1; c++) {
            Position p = new Position(row, c);
            if (!map.stopsExplosion(p) && !p.equals(getPosition())) {
                targets.add(p);
            }
        }
    }

    private void addSweepCol(GameMap map, int col, Set<Position> targets) {
        for (int r = 1; r < GameMap.HEIGHT - 1; r++) {
            Position p = new Position(r, col);
            if (!map.stopsExplosion(p) && !p.equals(getPosition())) {
                targets.add(p);
            }
        }
    }
}
