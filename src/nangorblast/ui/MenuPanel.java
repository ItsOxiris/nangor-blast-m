package nangorblast.ui;

import nangorblast.common.Direction;
import nangorblast.engine.GameController;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class MenuPanel extends JPanel {
    private static final String[] LABELS = {
            "Start Mission",
            "How to Play",
            "Exit Game"
    };

    private final GameController controller;
    private final Rectangle[] buttonBounds = new Rectangle[LABELS.length];
    private int selectedIndex = 0;
    private int hoveredIndex = -1;
    private String errorMessage;

    public MenuPanel(GameController controller) {
        this.controller = controller;
        setPreferredSize(new Dimension(UiTheme.WINDOW_WIDTH, UiTheme.WINDOW_HEIGHT));
        setBackground(UiTheme.BUNKER_SLATE);

        int btnW = 280;
        int btnH = 46;
        int startX = (UiTheme.WINDOW_WIDTH - btnW) / 2;
        int startY = 238;
        for (int i = 0; i < LABELS.length; i++) {
            buttonBounds[i] = new Rectangle(startX, startY + i * 60, btnW, btnH);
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
        for (int i = 0; i < buttonBounds.length; i++) {
            if (buttonBounds[i].contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        repaint();
    }

    public void moveSelection(int delta) {
        selectedIndex = Math.floorMod(selectedIndex + delta, LABELS.length);
        repaint();
    }

    public void activateSelected() {
        switch (selectedIndex) {
            case 0 -> controller.startNewGame();
            case 1 -> controller.openHowToPlay();
            case 2 -> controller.exitGame();
            default -> {
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        UiTheme.enableCrispText(g);

        int cx = getWidth() / 2;

        g.setColor(UiTheme.STEEL_PANEL);
        g.fillRect(86, 54, getWidth() - 172, 126);
        g.setColor(UiTheme.STEEL_BEVEL);
        g.setStroke(new BasicStroke(2f));
        g.drawRect(86, 54, getWidth() - 172, 126);

        SpriteManager sprites = SpriteManager.getInstance();
        g.drawImage(sprites.getPlayerSprite(Direction.DOWN, false, 0), 112, 92, null);
        g.drawImage(sprites.getBossSprite("CERBERUS"), getWidth() - 160, 92, null);

        g.setFont(UiTheme.TITLE_FONT);
        g.setColor(UiTheme.PRIMARY_TEXT);
        UiTheme.drawCenteredString(g, "NANGOR BLAST", cx, 108);

        g.setFont(UiTheme.SUBTITLE_FONT);
        g.setColor(UiTheme.CYAN_REACTOR);
        UiTheme.drawCenteredString(g, "SECTOR E: BLACK FORTRESS", cx, 136);

        g.setFont(UiTheme.BODY_FONT);
        g.setColor(UiTheme.MUTED_LABEL);
        UiTheme.drawCenteredString(g, "Neutralize all 5 anomalies, defeat Cerberus & Altair, and reach Exit.", cx, 162);

        for (int i = 0; i < LABELS.length; i++) {
            UiTheme.drawActionButton(g, buttonBounds[i], LABELS[i], i == selectedIndex, i == hoveredIndex);
        }

        if (errorMessage != null && !errorMessage.isBlank()) {
            int boxX = 48;
            int boxY = 432;
            int boxW = getWidth() - 96;
            int boxH = 54;
            g.setColor(new Color(0x3B, 0x1D, 0x0A));
            g.fillRect(boxX, boxY, boxW, boxH);
            g.setColor(UiTheme.AMBER_HAZARD);
            g.drawRect(boxX, boxY, boxW, boxH);
            g.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 12));
            String clipped = errorMessage.length() > 74 ? errorMessage.substring(0, 71) + "..." : errorMessage;
            UiTheme.drawCenteredString(g, clipped, cx, boxY + 24);
            g.setColor(UiTheme.PRIMARY_TEXT);
            UiTheme.drawCenteredString(g, "Fix config/maps/black_fortress.txt and select Start Mission again.", cx, boxY + 43);
        } else {
            g.setFont(UiTheme.BODY_FONT);
            g.setColor(UiTheme.MUTED_LABEL);
            UiTheme.drawCenteredString(g, "Navigate: W/S or Up/Down  |  Confirm: Enter or Click", cx, 488);
        }

        g.dispose();
    }
}
