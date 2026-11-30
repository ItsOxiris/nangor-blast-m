public class Player {
    private static final int MAX_BOMB_CAPACITY = 3;
    private static final int MAX_BLAST_RANGE = 5;
    private static final double MAX_SPEED = 2.0;

    private Position position;
    private Direction direction;
    private int lives;
    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private double speed;
    private boolean invulnerable;
    private boolean remoteUnlocked;

    public Player(Position startPosition) {
        this.position = startPosition;
        this.direction = Direction.DOWN;
        this.lives = 3;
        this.bombCapacity = 1;
        this.activeBombs = 0;
        this.blastRange = 1;
        this.speed = 1.0;
        this.invulnerable = false;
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
        activeBombs -= 1;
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

}