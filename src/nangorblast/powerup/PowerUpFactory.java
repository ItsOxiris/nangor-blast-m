package nangorblast.powerup;

import nangorblast.common.Position;

import java.util.Random;

public class PowerUpFactory {
    private static final Random RANDOM = new Random();

    public static PowerUp createRandom(Position position) {
        int pick = RANDOM.nextInt(5);
        switch (pick) {
            case 0:
                return new BombUp(position);

            case 1:
                return new RangeUp(position);

            case 2:
                return new SpeedUp(position);

            case 3:
                return new RemoteDetonator(position);

            default:
                return new Heart(position);
        }
    }

    public static PowerUp createRemote(Position position) {
        return new RemoteDetonator(position);
    }
}