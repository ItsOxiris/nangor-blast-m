package nangorblast.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

public final class UiTheme {
    public static final int TILE_SIZE = 48;
    public static final int HUD_HEIGHT = 56;
    public static final int BOARD_WIDTH = 14 * TILE_SIZE;
    public static final int BOARD_HEIGHT = 10 * TILE_SIZE;
    public static final int WINDOW_WIDTH = BOARD_WIDTH;
    public static final int WINDOW_HEIGHT = HUD_HEIGHT + BOARD_HEIGHT;

    public static final Color BUNKER_SLATE = new Color(0x12, 0x16, 0x1F);
    public static final Color STEEL_PANEL = new Color(0x1E, 0x26, 0x33);
    public static final Color STEEL_BEVEL = new Color(0x33, 0x41, 0x55);
    public static final Color AMBER_HAZARD = new Color(0xF5, 0x9E, 0x0B);
    public static final Color CYAN_REACTOR = new Color(0x22, 0xD3, 0xEE);
    public static final Color PRIMARY_TEXT = new Color(0xF1, 0xF5, 0xF9);
    public static final Color MUTED_LABEL = new Color(0x94, 0xA3, 0xB8);

    public static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 28);
    public static final Font SUBTITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    public static final Font BUTTON_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    public static final Font BODY_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font LABEL_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    public static final Font COUNTER_FONT = new Font(Font.MONOSPACED, Font.BOLD, 17);

    private UiTheme() {
    }

    public static void enableCrispText(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    public static void drawActionButton(Graphics2D g, Rectangle bounds, String label, boolean focused, boolean hovered) {
        g.setColor(focused ? new Color(0x16, 0x30, 0x42) : (hovered ? new Color(0x25, 0x30, 0x41) : STEEL_PANEL));
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);

        g.setColor(focused ? CYAN_REACTOR : (hovered ? PRIMARY_TEXT : STEEL_BEVEL));
        g.setStroke(new BasicStroke(focused ? 2.5f : 1.5f));
        g.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);

        g.setFont(BUTTON_FONT);
        String text = focused ? "[ >  " + label + "  < ]" : label;
        FontMetrics fm = g.getFontMetrics();
        int tx = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
        int ty = bounds.y + (bounds.height + fm.getAscent() - fm.getDescent()) / 2;
        g.setColor(focused ? CYAN_REACTOR : PRIMARY_TEXT);
        g.drawString(text, tx, ty);
    }

    public static void drawCenteredString(Graphics2D g, String text, int centerX, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, centerX - fm.stringWidth(text) / 2, y);
    }
}
