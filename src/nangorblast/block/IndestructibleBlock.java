package nangorblast.block;

import nangorblast.common.Position;

/** F04.2.1 - Block yang tidak dapat dihancurkan oleh bomb apa pun. */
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
