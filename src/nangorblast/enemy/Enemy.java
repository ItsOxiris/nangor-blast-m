package nangorblast.enemy;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.GameMap;
import java.util.function.Predicate;

public abstract class Enemy {
    private volatile Position position;
    private volatile int health;
    private final double speed;
    private final int scoreValue;
    private volatile boolean active = true;
    private volatile Direction direction = Direction.DOWN;

    protected Enemy(Position position, int health, double speed, int scoreValue) {
        this.position = position;
        this.health = health;
        this.speed = speed;
        this.scoreValue = scoreValue;
    }

    public Position getPosition() {
        return position;
    }

    protected final void setPosition(Position position) {
        this.position = position;
    }

    public int getHealth() {
        return health;
    }

    protected final void setHealth(int health) {
        this.health = health;
    }

    public double getSpeed() {
        return speed;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public Direction getDirection() {
        return direction;
    }

    protected final void setDirection(Direction direction) {
        this.direction = direction;
    }

    public abstract void takeDamage(int damage);

    public abstract void update(double dt, GameMap map, Position playerPos, Predicate<Position> blockedTile);
}
