package nangorblast.block;

import nangorblast.common.Position;

public class ReinforcedBlock extends DestructibleBlock {
    public static final char SYMBOL = 'R';

    public ReinforcedBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(boolean canDestroyReinforced) {
        return canDestroyReinforced;
    }

    @Override
    public char getSymbol() {
        return SYMBOL;
    }
}
