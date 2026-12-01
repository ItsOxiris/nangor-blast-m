package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.enemy.BossEnemy;
import nangorblast.enemy.Enemy;
import nangorblast.map.GameMap;
import nangorblast.player.Player;

import java.util.List;

public class Explosion {
    private static final double DURATION = 0.5;

    private Position position;
    private int blastRange;
    private double duration;
    private Player owner;
    private boolean active;
    private boolean destroyReinforced;
    private int bossDamage;
    private List<Position> blastArea;
    private boolean damageApplied;

    public Explosion(Position position, int blastRange, Player owner, boolean destroyReinforced, int bossDamage) {
        this.position = position;
        this.blastRange = blastRange;
        this.owner = owner;
        this.destroyReinforced = destroyReinforced;
        this.bossDamage = bossDamage;
        this.duration = DURATION;
        this.active = true;
        this.blastArea = null;
        this.damageApplied = false;
    }

    public Player getOwner() {
        return owner;
    }

    public int getBossDamage() {
        return bossDamage;
    }

    public double getDuration() {
        return duration;
    }

    public boolean isActive() {
        return active;
    }
    
    public Position getPosition() {
        return position;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public boolean canDestroyReinforced() {
        return destroyReinforced;
    }

    public void update(double deltaTime) {
        if (!active) {
        return;
        }
        duration -= deltaTime;
        if (duration <= 0) {
            duration = 0;
            active = false;
        }
    }

    public List<Position> getBlastArea(GameMap map) {
        if (blastArea == null) {
            blastArea = map.getBlastArea(position, blastRange, destroyReinforced);
        }
        return blastArea;
    }

    public int applyDamage(GameMap map, Player player, List<Enemy> enemies, List<Bomb> bombs) {
        if (damageApplied) {
            return 0;
        }
        damageApplied = true;
        List<Position> area = getBlastArea(map);
        int score = 0;

        if (area.contains(player.getPosition())) {
            player.takeDamage();
        }

        for (Enemy e : enemies) {
            if (e.isActive() && area.contains(e.getPosition())) {
                if (e instanceof BossEnemy) {
                    e.takeDamage(bossDamage);
                } else {
                    e.takeDamage(1);
                }
                if (!e.isActive()) {
                    score += e.getScoreValue();
                }
            }
        }
        // TODO bom: picu bom aktif di area (menunggu Bomb.trigger)
        return score;
    }
}