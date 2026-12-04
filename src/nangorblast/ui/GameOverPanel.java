package nangorblast.ui;

import nangorblast.engine.GameController;
import nangorblast.engine.GameState;
import nangorblast.score.ScoreManager;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class GameOverPanel extends JPanel {
    private static final String[] LABELS = {
            "Play Again",
            "Main Menu"
    };

    private final GameController controller;
    private final Rectangle[] buttons = new Rectangle[LABELS.length];
    private GameState outcome = GameState.LOSE;
    private int selectedIndex = 0;
    private int hoveredIndex = -1;

    public GameOverPanel(GameController controller) {
        this.controller = controller;
        setPreferredSize(new Dimension(UiTheme.WINDOW_WIDTH, UiTheme.WINDOW_HEIGHT));
        setBackground(UiTheme.BUNKER_SLATE);

        int btnW = 240;
        int btnH = 44;
        int startX = (UiTheme.WINDOW_WIDTH - btnW) / 2;
        int startY = 358;
        for (int i = 0; i < LABELS.length; i++) {
            buttons[i] = new Rectangle(startX, startY + i * 56, btnW, btnH);
        }

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int hit = hitTest(e.getX(), e.getY());
                if (hit != hoveredIndex) {
                    hoveredIndex = hit;
                    if (hit >= 0) {
                        selectedIndex = hit;
                    }
                    setCursor(Cursor.getPredefinedCursor(hit >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                int hit = hitTest(e.getX(), e.getY());
                if (hit >= 0) {
                    selectedIndex = hit;
                    activateSelected();
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private int hitTest(int x, int y) {
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i].contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    public void setOutcome(GameState outcome) {
        this.outcome = outcome;
        this.selectedIndex = 0;
        this.hoveredIndex = -1;
        repaint();
    }

    public void moveSelection(int delta) {
        selectedIndex = Math.floorMod(selectedIndex + delta, LABELS.length);
        repaint();
    }

    public void activateSelected() {
        if (selectedIndex == 0) {
            controller.restartGame();
        } else {
            controller.returnToMenu();
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        UiTheme.enableCrispText(g);

        int cx = getWidth() / 2;
        boolean win = outcome == GameState.WIN;

        g.setColor(UiTheme.STEEL_PANEL);
        g.fillRect(116, 68, getWidth() - 232, 256);
        g.setColor(win ? UiTheme.CYAN_REACTOR : UiTheme.AMBER_HAZARD);
        g.setStroke(new BasicStroke(2.5f));
        g.drawRect(116, 68, getWidth() - 232, 256);

        g.setFont(UiTheme.TITLE_FONT);
        UiTheme.drawCenteredString(g, win ? "MISSION COMPLETE" : "MISSION FAILED", cx, 118);

        g.setFont(UiTheme.BODY_FONT);
        g.setColor(UiTheme.MUTED_LABEL);
        UiTheme.drawCenteredString(
                g,
                win ? "Black Fortress cleared and Deeper reached extraction."
                        : "Deeper ran out of lives or time inside Black Fortress.",
                cx,
                148
        );

        ScoreManager sm = controller.getGame().getScoreManager();
        g.setFont(UiTheme.COUNTER_FONT);
        g.setColor(UiTheme.PRIMARY_TEXT);
        g.drawString(String.format("Combat Score : %6d", sm.getCombatScore()), cx - 125, 194);
        g.drawString(String.format("Life Bonus   : %6d", sm.getLifeBonus()), cx - 125, 224);
        g.drawString(String.format("Time Bonus   : %6d", sm.getTimeBonus()), cx - 125, 254);

        g.setColor(win ? UiTheme.CYAN_REACTOR : UiTheme.AMBER_HAZARD);
        g.drawString(String.format("FINAL SCORE  : %6d", sm.getScore()), cx - 125, 294);

        for (int i = 0; i < LABELS.length; i++) {
            UiTheme.drawActionButton(g, buttons[i], LABELS[i], i == selectedIndex, i == hoveredIndex);
        }

        g.dispose();
    }
}
