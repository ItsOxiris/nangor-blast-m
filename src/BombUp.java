public class BombUp extends PowerUp {

    public BombUp(Position position) {
        super(PowerUpType.BOMB_UP, position);
    }

    @Override
    public void applyPlayer(Player player) {
        player.addBombCapacity();
    }
}