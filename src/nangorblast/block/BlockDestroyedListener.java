package nangorblast.block;

/**
 * Observer yang diberi tahu setiap kali sebuah block hancur.
 * Contoh pemakaian: F06 memutuskan drop Power-Up 30%, logger mencatat kejadian.
 */
@FunctionalInterface
public interface BlockDestroyedListener {
    void onBlockDestroyed(Block block);
}
