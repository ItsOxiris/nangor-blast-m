package nangorblast.block;

import java.util.Optional;

import nangorblast.common.Position;

/** Factory pembuat Block dari simbol legenda map (F07.2). */
public final class BlockFactory {
    private BlockFactory() {
    }

    /** @return block untuk simbol tersebut, atau kosong jika simbol bukan block. */
    public static Optional<Block> fromSymbol(char symbol, Position position) {
        return switch (symbol) {
            case IndestructibleBlock.SYMBOL -> Optional.of(new IndestructibleBlock(position));
            case DestructibleBlock.SYMBOL -> Optional.of(new DestructibleBlock(position));
            case ReinforcedBlock.SYMBOL -> Optional.of(new ReinforcedBlock(position));
            default -> Optional.empty();
        };
    }
}
