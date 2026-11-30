package nangorblast.block;

import nangorblast.common.Position;

public class IndestructibleBlock extends Block {
    public static final char SYMBOL = '#';

    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(boolean canDestroyReinforced) {
        return false;
    }

    @Override
    public char getSymbol() {
        return SYMBOL;
    }
}
