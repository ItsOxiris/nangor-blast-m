package nangorblast.block;

@FunctionalInterface
public interface BlockDestroyedListener {
    void onBlockDestroyed(Block block);
}
