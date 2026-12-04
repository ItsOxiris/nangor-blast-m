package nangorblast.ui;

import nangorblast.engine.GameController;
import nangorblast.engine.GameState;
import nangorblast.engine.GameView;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class MainFrame extends JFrame implements GameView {
    private static final String CARD_MENU = "MENU";
    private static final String CARD_HOW_TO_PLAY = "HOW_TO_PLAY";
    private static final String CARD_GAME = "GAME";
    private static final String CARD_GAME_OVER = "GAME_OVER";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(cardLayout);
    private final MenuPanel menuPanel;
    private final HowToPlayPanel howToPlayPanel;
    private final GameScreenPanel gameScreenPanel;
    private final GameOverPanel gameOverPanel;
    private volatile String activeCard = CARD_MENU;

    public MainFrame(GameController controller) {
        super("Nangor Blast - Black Fortress");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        this.menuPanel = new MenuPanel(controller);
        this.howToPlayPanel = new HowToPlayPanel(controller);
        this.gameScreenPanel = new GameScreenPanel(controller);
        this.gameOverPanel = new GameOverPanel(controller);

        rootPanel.add(menuPanel, CARD_MENU);
        rootPanel.add(howToPlayPanel, CARD_HOW_TO_PLAY);
        rootPanel.add(gameScreenPanel, CARD_GAME);
        rootPanel.add(gameOverPanel, CARD_GAME_OVER);
        setContentPane(rootPanel);
        pack();
        setLocationRelativeTo(null);

        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                controller.onKeyPressed(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                controller.onKeyReleased(e.getKeyCode());
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.getEngine().stop();
            }
        });
    }

    private void switchCardOnEdt(String card) {
        Runnable action = () -> {
            activeCard = card;
            cardLayout.show(rootPanel, card);
            requestFocusInWindow();
            rootPanel.repaint();
        };
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }

    @Override
    public void showMenu() {
        switchCardOnEdt(CARD_MENU);
    }

    @Override
    public void showHowToPlay() {
        switchCardOnEdt(CARD_HOW_TO_PLAY);
    }

    @Override
    public boolean isHowToPlayVisible() {
        return CARD_HOW_TO_PLAY.equals(activeCard);
    }

    @Override
    public void showMapError(String message) {
        SwingUtilities.invokeLater(() -> menuPanel.setErrorMessage(message));
    }

    @Override
    public void showGame() {
        switchCardOnEdt(CARD_GAME);
    }

    @Override
    public void showPauseOverlay(boolean visible) {
        SwingUtilities.invokeLater(() -> gameScreenPanel.setPauseVisible(visible));
    }

    @Override
    public void showGameOver(GameState outcome) {
        SwingUtilities.invokeLater(() -> {
            gameOverPanel.setOutcome(outcome);
            activeCard = CARD_GAME_OVER;
            cardLayout.show(rootPanel, CARD_GAME_OVER);
            requestFocusInWindow();
        });
    }

    @Override
    public void requestBoardRepaint() {
        SwingUtilities.invokeLater(gameScreenPanel::repaint);
    }

    @Override
    public void moveMenuSelection(int delta) {
        SwingUtilities.invokeLater(() -> menuPanel.moveSelection(delta));
    }

    @Override
    public void activateMenuSelection() {
        SwingUtilities.invokeLater(menuPanel::activateSelected);
    }

    @Override
    public void movePauseSelection(int delta) {
        SwingUtilities.invokeLater(() -> gameScreenPanel.movePauseSelection(delta));
    }

    @Override
    public void activatePauseSelection() {
        SwingUtilities.invokeLater(gameScreenPanel::activatePauseSelection);
    }

    @Override
    public void moveGameOverSelection(int delta) {
        SwingUtilities.invokeLater(() -> gameOverPanel.moveSelection(delta));
    }

    @Override
    public void activateGameOverSelection() {
        SwingUtilities.invokeLater(gameOverPanel::activateSelected);
    }

    @Override
    public void closeWindow() {
        SwingUtilities.invokeLater(() -> {
            dispose();
            System.exit(0);
        });
    }
}
