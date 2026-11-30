package nangorblast.block;

import java.util.Optional;

import nangorblast.common.Position;

public final class BlockFactory {
    private BlockFactory() {
    }

    /** Kosong kalau simbolnya bukan block */
    public static Optional<Block> fromSymbol(char symbol, Position position) {
        return switch (symbol) {
            case IndestructibleBlock.SYMBOL -> Optional.of(new IndestructibleBlock(position));
            case DestructibleBlock.SYMBOL -> Optional.of(new DestructibleBlock(position));
            case ReinforcedBlock.SYMBOL -> Optional.of(new ReinforcedBlock(position));
            default -> Optional.empty();
        };
    }
}
