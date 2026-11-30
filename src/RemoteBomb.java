public class RemoteBomb extends Bomb {

    private boolean triggered;

    public RemoteBomb(Player owner, Position putPosition) {
        super(owner, putPosition);
        this.triggered = false;
    }

    @Override
    public boolean shouldExplode() {
        return isActive() && triggered;
    }

    @Override
    public int calculateRange() {
        return getBlastRange();
    }

    public void detonate() {
        triggered = true;
    }
}