package nangorblast.block;

import nangorblast.common.Position;

/**
 * F04.2.3 - Block yang hanya bisa dihancurkan oleh Pumped Bomb.
 * Explosion dari Normal Bomb dan Remote Bomb tetap berhenti di sini tanpa merusaknya.
 */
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
