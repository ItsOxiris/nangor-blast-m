package nangorblast.block;

import nangorblast.common.Position;

/**
 * F04.2.2 - Block yang dapat dihancurkan oleh Explosion jenis apa pun.
 * Drop Power-Up (30%) diurus F06 lewat {@link BlockDestroyedListener}.
 */
public class DestructibleBlock extends Block {
    public static final char SYMBOL = 'D';

    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(boolean canDestroyReinforced) {
        return true;
    }

    /** Apakah block ini berpeluang menjatuhkan Power-Up ketika hancur. */
    public boolean canDropPowerUp() {
        return true;
    }

    @Override
    public char getSymbol() {
        return SYMBOL;
    }
}
