public class RangeUp extends PowerUp {

    public RangeUp(Position position) {
        super(PowerUpType.RANGE_UP, position);
    }

    @Override
    public void applyPlayer(Player player) {
        player.addBlastRange();
    }
}