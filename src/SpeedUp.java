public class SpeedUp extends PowerUp {

    public SpeedUp(Position position) {
        super(PowerUpType.SPEED_UP, position);
    }

    @Override
    public void applyPlayer(Player player) {
        player.addSpeed();
    }
}