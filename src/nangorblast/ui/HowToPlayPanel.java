package nangorblast.ui;

import nangorblast.engine.GameController;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class HowToPlayPanel extends JPanel {
    private final GameController controller;
    private final Rectangle backButton = new Rectangle((UiTheme.WINDOW_WIDTH - 240) / 2, 462, 240, 44);
    private boolean hovered = false;

    public HowToPlayPanel(GameController controller) {
        this.controller = controller;
        setPreferredSize(new Dimension(UiTheme.WINDOW_WIDTH, UiTheme.WINDOW_HEIGHT));
        setBackground(UiTheme.BUNKER_SLATE);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean hit = backButton.contains(e.getPoint());
                if (hit != hovered) {
                    hovered = hit;
                    setCursor(Cursor.getPredefinedCursor(hit ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (backButton.contains(e.getPoint())) {
                    controller.openMenu();
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        UiTheme.enableCrispText(g);

        int cx = getWidth() / 2;
        g.setFont(UiTheme.TITLE_FONT);
        g.setColor(UiTheme.PRIMARY_TEXT);
        UiTheme.drawCenteredString(g, "MISSION BRIEFING & CONTROLS", cx, 50);

        g.setColor(UiTheme.STEEL_PANEL);
        g.fillRect(36, 70, getWidth() - 72, 158);
        g.setColor(UiTheme.STEEL_BEVEL);
        g.setStroke(new BasicStroke(2f));
        g.drawRect(36, 70, getWidth() - 72, 158);

        g.setFont(UiTheme.SUBTITLE_FONT);
        g.setColor(UiTheme.CYAN_REACTOR);
        g.drawString("OBJECTIVE & BLACK FORTRESS SECURITY", 54, 98);

        g.setFont(UiTheme.BODY_FONT);
        g.setColor(UiTheme.PRIMARY_TEXT);
        String[] rules = {
                "1. Defeat all 5 Normal Enemies, then defeat Cerberus (HP 4) and Altair (HP 4).",
                "2. Bosses take bomb damage only in the first 4s of cooldown after an attack.",
                "3. Step on a Red Switch (S) to open Gates and disable Lasers for 6 seconds.",
                "4. Warning (!) flashes at 5s; at 6s Lasers reactivate and Gates close when clear.",
                "5. After all enemies and both bosses fall, enter Exit Portal (X) before 05:00."
        };
        for (int i = 0; i < rules.length; i++) {
            g.drawString(rules[i], 54, 124 + i * 21);
        }

        int colW = (getWidth() - 88) / 2;
        g.setColor(UiTheme.STEEL_PANEL);
        g.fillRect(36, 246, colW, 194);
        g.fillRect(52 + colW, 246, colW, 194);
        g.setColor(UiTheme.STEEL_BEVEL);
        g.drawRect(36, 246, colW, 194);
        g.drawRect(52 + colW, 246, colW, 194);

        g.setFont(UiTheme.SUBTITLE_FONT);
        g.setColor(UiTheme.CYAN_REACTOR);
        g.drawString("KEYBOARD CONTROLS", 50, 274);
        g.drawString("BOMB ARSENAL & SCORING", 66 + colW, 274);

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(UiTheme.PRIMARY_TEXT);
        String[] controls = {
                "WASD / Arrows : Move Deeper",
                "B or Space : Place Selected Bomb",
                "E : Cycle Normal / Pumped / Remote",
                "Q : Detonate Active Remote Bombs",
                "Esc or P : Pause / Resume Game"
        };
        for (int i = 0; i < controls.length; i++) {
            g.drawString(controls[i], 50, 302 + i * 24);
        }

        String[] arsenal = {
                "Normal : 3.0s fuse, base range, 1 boss dmg",
                "Pumped : 4.5s fuse, +2 range, 2 boss dmg",
                "Remote : Unlocked by Radar item, press Q",
                "Score : Enemy +100, Bosses +250 each",
                "Win Bonus : +100/Life, +10/Second left"
        };
        for (int i = 0; i < arsenal.length; i++) {
            g.drawString(arsenal[i], 66 + colW, 302 + i * 24);
        }

        UiTheme.drawActionButton(g, backButton, "Back to Menu (Esc)", true, hovered);
        g.dispose();
    }
}
