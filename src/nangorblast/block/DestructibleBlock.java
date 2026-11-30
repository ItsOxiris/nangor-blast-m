package nangorblast.block;

import nangorblast.common.Position;

public class DestructibleBlock extends Block {
    public static final char SYMBOL = 'D';

    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(boolean canDestroyReinforced) {
        return true;
    }

    public boolean canDropPowerUp() {
        return true;
    }

    @Override
    public char getSymbol() {
        return SYMBOL;
    }
}
