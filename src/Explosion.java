public class Explosion {
    private static final double DURATION = 0.5;

    private Position position;
    private int blastRange;
    private double duration;
    private Player owner;
    private boolean active;
    private boolean destroyReinforced;
    private int bossDamage;

    public Explosion(Position position, int blastRange, Player owner, boolean destroyReinforced, int bossDamage) {
        this.position = position;
        this.blastRange = blastRange;
        this.owner = owner;
        this.destroyReinforced = destroyReinforced;
        this.bossDamage = bossDamage;
        this.duration = DURATION;
        this.active = true;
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

}