package nangorblast.player;

import nangorblast.bomb.Bomb;
import nangorblast.bomb.BombType;
import nangorblast.bomb.NormalBomb;
import nangorblast.bomb.PumpedBomb;
import nangorblast.bomb.RemoteBomb;
import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.GameMap;
import nangorblast.powerup.PowerUp;

import java.util.List;

public class Player {
    private static final int MAX_BOMB_CAPACITY = 3;
    private static final int MAX_BLAST_RANGE = 5;
    private static final double MAX_SPEED = 2.0;
    private static final double RESPAWN_INVULNERABLE_TIME = 1.5;

    private Position position;
    private Direction direction;
    private int lives;
    private int bombCapacity;
    private int activeBombs;
    private BombType selectedBomb;
    private int blastRange;
    private double speed;
    private boolean invulnerable;
    private boolean remoteUnlocked;
    private Position spawnPosition;
    private double invulnerableTimer;

    public Player(Position startPosition) {
        this.spawnPosition = startPosition;
        this.position = startPosition;
        this.direction = Direction.DOWN;
        this.lives = 3;
        this.bombCapacity = 1;
        this.activeBombs = 0;
        this.selectedBomb = BombType.NORMAL;
        this.blastRange = 1;
        this.speed = 1.0;
        this.invulnerable = false;
        this.invulnerableTimer = 0;
        this.remoteUnlocked = false;
    }

    public Position getPosition() {
        return position;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getLives() {
        return lives;
    }

    public void addLife() {
        if (lives < 5) {
            lives ++;
        }
    }

    public int getBombCapacity() {
        return bombCapacity;
    }

    public void addBombCapacity() {
        if (bombCapacity < MAX_BOMB_CAPACITY) {
            bombCapacity ++;
        }
    }

    public int getActiveBombs() {
        return activeBombs;
    }

    public void releaseActiveBombs() {
        if (activeBombs > 0) {
            activeBombs -= 1;
        }
    }

    public int getBlastRange() {
        return blastRange;
    }
    
    public void addBlastRange() {
        if (blastRange < MAX_BLAST_RANGE){
            blastRange ++;
        }
    }

    public double getSpeed() {
        return speed;
    }
    
    public void addSpeed() {
        if (speed < MAX_SPEED) {
            speed += 0.5;
        }
    }

    public boolean isInvulnerable() {
        return invulnerable;
    }

    public boolean hasRemote() {
        return remoteUnlocked;
    }

    public void takeRemote() {
        remoteUnlocked = true;
    }

    public boolean canPlaceBomb(GameMap map) {
        if (bombCapacity <= activeBombs) {
            return false;
        }
        if (map.canPlaceBomb(position)) {
            return true;
        }
        return false;
    }

    public void switchBomb() {
        if (selectedBomb == BombType.NORMAL) {
            selectedBomb = BombType.PUMPED;
        }
        else if (selectedBomb == BombType.PUMPED) {
            if (hasRemote()) {
                selectedBomb = BombType.REMOTE;
            }
            else {
                selectedBomb = BombType.NORMAL;
            }
        }
        else {
            selectedBomb = BombType.NORMAL;
        }
    }

    public BombType getSelectedBomb() {
        return selectedBomb;
    }

    public Bomb placeBomb(GameMap map) {
        if (!canPlaceBomb(map)) {
            return null;
        }
        Bomb bomb = null;
        if (selectedBomb == BombType.NORMAL) {
            bomb = new NormalBomb(this, position);
        }
        else if (selectedBomb == BombType.PUMPED) {
            bomb = new PumpedBomb(this, position);
        }
        else {
            bomb = new RemoteBomb(this, position);
        }
        activeBombs ++;
        return bomb;
    }

    public boolean move(Direction dir, GameMap map) {
        this.direction = dir;
        Position destination = position.move(dir);
        if (map.isWalkable(destination)) {
            this.position = destination;
            return true;
        }
        return false;
    }

    public void gainPowerUp(PowerUp powerUp) {
        if (!powerUp.isActive()) {
            return;
        }
        powerUp.applyPlayer(this);
        powerUp.take();
    }

    public void takeDamage() {
        if (invulnerable) {
            return;
        }
        lives --;
        if (lives > 0) {
            respawn();
        }
    }

    public void respawn() {
        this.position = spawnPosition;
        this.invulnerable = true;
        this.invulnerableTimer = RESPAWN_INVULNERABLE_TIME;
    }

    public void update(double deltaTime) {
        if (invulnerable) {
            invulnerableTimer -= deltaTime;
        }
        if (invulnerableTimer <= 0) {
            invulnerable = false;
            invulnerableTimer = 0;
        }
    }

    public boolean isDead() {
        return lives <= 0;
    }

    public void detonateAll(List<Bomb> bombs) {
        if (!hasRemote()) {
            return;
        }
        for (Bomb b : bombs) {
            if (b instanceof RemoteBomb && b.getOwner() == this && b.isActive()) {
                ((RemoteBomb) b).detonate();
            }
        }
    }
}

