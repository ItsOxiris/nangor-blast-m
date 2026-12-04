package nangorblast;

import nangorblast.engine.GameController;
import nangorblast.map.MapLoader;
import nangorblast.ui.MainFrame;
import javax.swing.SwingUtilities;

public final class NangorBlast {
    private NangorBlast() {
    }

    public static void main(String[] args) {
        String mapPath = args.length > 0 ? args[0] : MapLoader.DEFAULT_MAP;
        SwingUtilities.invokeLater(() -> {
            GameController controller = new GameController(mapPath);
            MainFrame frame = new MainFrame(controller);
            controller.attachView(frame);
            frame.setVisible(true);
        });
    }
}
