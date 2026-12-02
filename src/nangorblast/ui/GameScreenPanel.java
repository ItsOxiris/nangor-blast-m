package nangorblast.ui;

import nangorblast.block.Block;
import nangorblast.block.DestructibleBlock;
import nangorblast.block.IndestructibleBlock;
import nangorblast.block.ReinforcedBlock;
import nangorblast.bomb.Bomb;
import nangorblast.bomb.BombType;
import nangorblast.bomb.Explosion;
import nangorblast.bomb.PumpedBomb;
import nangorblast.bomb.RemoteBomb;
import nangorblast.bomb.TimedBomb;
import nangorblast.common.Position;
import nangorblast.enemy.BossEnemy;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.NormalEnemy;
import nangorblast.engine.Game;
import nangorblast.engine.GameController;
import nangorblast.map.GameMap;
import nangorblast.map.mechanism.BlackFortressMechanism;
import nangorblast.map.tile.ExitTile;
import nangorblast.map.tile.GateTile;
import nangorblast.map.tile.LaserTrapTile;
import nangorblast.map.tile.SwitchTile;
import nangorblast.map.tile.Tile;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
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
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Optional;

public final class GameScreenPanel extends JPanel {
    private static final String[] PAUSE_LABELS = {
            "Resume Mission",
            "Restart Mission",
            "Main Menu"
    };

    private final GameController controller;
    private final Rectangle[] pauseButtons = new Rectangle[PAUSE_LABELS.length];
    private volatile boolean pauseVisible = false;
    private int pauseSelection = 0;
    private int pauseHovered = -1;

    public GameScreenPanel(GameController controller) {
        this.controller = controller;
        setPreferredSize(new Dimension(UiTheme.WINDOW_WIDTH, UiTheme.WINDOW_HEIGHT));
        setBackground(UiTheme.BUNKER_SLATE);
        setDoubleBuffered(true);

        int btnW = 240;
        int btnH = 42;
        int startX = (UiTheme.WINDOW_WIDTH - btnW) / 2;
        int startY = 216;
        for (int i = 0; i < PAUSE_LABELS.length; i++) {
            pauseButtons[i] = new Rectangle(startX, startY + i * 54, btnW, btnH);
        }

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (!pauseVisible) {
                    setCursor(Cursor.getDefaultCursor());
                    return;
                }
                int hit = hitPauseButton(e.getX(), e.getY());
                if (hit != pauseHovered) {
                    pauseHovered = hit;
                    if (hit >= 0) {
                        pauseSelection = hit;
                    }
                    setCursor(Cursor.getPredefinedCursor(hit >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (!pauseVisible) {
                    return;
                }
                int hit = hitPauseButton(e.getX(), e.getY());
                if (hit >= 0) {
                    pauseSelection = hit;
                    activatePauseSelection();
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private int hitPauseButton(int x, int y) {
        for (int i = 0; i < pauseButtons.length; i++) {
            if (pauseButtons[i].contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    public void setPauseVisible(boolean visible) {
        this.pauseVisible = visible;
        if (visible) {
            this.pauseSelection = 0;
            this.pauseHovered = -1;
        }
        setCursor(Cursor.getDefaultCursor());
        repaint();
    }

    public void movePauseSelection(int delta) {
        pauseSelection = Math.floorMod(pauseSelection + delta, PAUSE_LABELS.length);
        repaint();
    }

    public void activatePauseSelection() {
        switch (pauseSelection) {
            case 0 -> controller.resumeGame();
            case 1 -> controller.restartGame();
            case 2 -> controller.returnToMenu();
            default -> {
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        UiTheme.enableCrispText(g);

        Game game = controller.getGame();
        GameMap map = game.getCurrentMap();
        Player player = game.getPlayer();
        int animTick = pauseVisible ? 0 : (int) ((System.currentTimeMillis() / 180L) & 0x7FFF);

        drawHud(g, game, player);
        if (map != null && player != null) {
            drawBoard(g, game, map, player, animTick);
        }
        if (pauseVisible) {
            drawPauseModal(g);
        }

        g.dispose();
    }

    private void drawHud(Graphics2D g, Game game, Player player) {
        g.setColor(UiTheme.STEEL_PANEL);
        g.fillRect(0, 0, getWidth(), UiTheme.HUD_HEIGHT);
        g.setColor(UiTheme.STEEL_BEVEL);
        g.drawLine(0, UiTheme.HUD_HEIGHT - 1, getWidth(), UiTheme.HUD_HEIGHT - 1);

        SpriteManager sprites = SpriteManager.getInstance();
        int lives = player != null ? player.getLives() : 0;

        g.setFont(UiTheme.LABEL_FONT);
        g.setColor(UiTheme.MUTED_LABEL);
        g.drawString("LIVES", 14, 16);
        for (int i = 0; i < lives; i++) {
            g.drawImage(sprites.getHudHeart(), 12 + i * 24, 22, null);
        }

        g.setColor(UiTheme.MUTED_LABEL);
        g.drawString("SELECTED BOMB [E]", 148, 16);
        if (player != null) {
            g.setFont(UiTheme.COUNTER_FONT);
            g.setColor(UiTheme.CYAN_REACTOR);
            String bombText = player.getSelectedBomb().name()
                    + " (" + player.getActiveBombs() + "/" + player.getBombCapacity() + ")"
                    + (player.hasRemote() ? " [Q]" : "");
            g.drawString(bombText, 148, 40);
        }

        BossEnemy boss = game.getActiveBoss();
        g.setFont(UiTheme.LABEL_FONT);
        g.setColor(UiTheme.MUTED_LABEL);
        if (boss != null) {
            String bossTag = boss.getName() + (boss.isVulnerable() ? " [VULNERABLE]" : "");
            g.drawString(bossTag, 316, 16);
            int barX = 316;
            int barY = 24;
            int barW = 136;
            int barH = 16;
            g.setColor(UiTheme.BUNKER_SLATE);
            g.fillRect(barX, barY, barW, barH);
            int fillW = (int) Math.round((boss.getHealth() / (double) boss.getMaxHealth()) * barW);
            g.setColor(boss.isVulnerable() ? UiTheme.CYAN_REACTOR : UiTheme.AMBER_HAZARD);
            g.fillRect(barX, barY, fillW, barH);
            g.setColor(UiTheme.STEEL_BEVEL);
            g.drawRect(barX, barY, barW, barH);
        } else {
            g.drawString("BOSS STATUS", 316, 16);
            g.setFont(UiTheme.BODY_FONT);
            g.setColor(game.areAllEnemiesDefeated() ? UiTheme.CYAN_REACTOR : UiTheme.PRIMARY_TEXT);
            g.drawString(game.areAllEnemiesDefeated() ? "EXIT UNLOCKED" : "CLEARING SECTOR", 316, 39);
        }

        g.setFont(UiTheme.LABEL_FONT);
        g.setColor(UiTheme.MUTED_LABEL);
        g.drawString("SCORE", 476, 16);
        g.setFont(UiTheme.COUNTER_FONT);
        g.setColor(UiTheme.PRIMARY_TEXT);
        g.drawString(String.format("%05d", game.getScoreManager().getScore()), 476, 40);

        int secs = game.getRemainingSeconds();
        g.setFont(UiTheme.LABEL_FONT);
        g.setColor(UiTheme.MUTED_LABEL);
        g.drawString("TIME", 584, 16);
        g.setFont(UiTheme.COUNTER_FONT);
        g.setColor(secs < 60 ? UiTheme.AMBER_HAZARD : UiTheme.PRIMARY_TEXT);
        g.drawString(String.format("%02d:%02d", secs / 60, secs % 60), 584, 40);
    }

    private void drawBoard(Graphics2D g, Game game, GameMap map, Player player, int animTick) {
        SpriteManager sprites = SpriteManager.getInstance();
        int yOff = UiTheme.HUD_HEIGHT;
        int ts = UiTheme.TILE_SIZE;
        boolean exitUnlocked = game.areAllEnemiesDefeated();
        boolean switchActive = map.getMechanism() instanceof BlackFortressMechanism bfm && bfm.isSwitchActive();

        for (int r = 0; r < GameMap.HEIGHT; r++) {
            for (int c = 0; c < GameMap.WIDTH; c++) {
                Position pos = new Position(r, c);
                int px = c * ts;
                int py = yOff + r * ts;

                g.drawImage(sprites.getFloorTile(), px, py, null);

                Tile tile = map.getTile(pos);
                if (tile instanceof SwitchTile) {
                    g.drawImage(sprites.getSwitchSprite(switchActive), px, py, null);
                } else if (tile instanceof GateTile gate) {
                    g.drawImage(sprites.getGateSprite(gate.getState()), px, py, null);
                } else if (tile instanceof LaserTrapTile laser) {
                    g.drawImage(sprites.getLaserSprite(laser.getState(), animTick), px, py, null);
                } else if (tile instanceof ExitTile) {
                    g.drawImage(sprites.getExitSprite(exitUnlocked, animTick), px, py, null);
                }

                Optional<Block> optBlock = map.getBlockAt(pos);
                if (optBlock.isPresent()) {
                    Block block = optBlock.get();
                    // ReinforcedBlock extends DestructibleBlock, so match ReinforcedBlock first.
                    BufferedImage blockImg = switch (block) {
                        case IndestructibleBlock ignored -> sprites.getIndestructibleWall();
                        case ReinforcedBlock ignored -> sprites.getReinforcedBlock();
                        case DestructibleBlock ignored -> sprites.getDestructibleCrate();
                        default -> sprites.getDestructibleCrate();
                    };
                    g.drawImage(blockImg, px, py, null);
                }
            }
        }

        BossEnemy boss = game.getActiveBoss();
        if (boss != null) {
            for (Position warn : boss.getWarningTiles()) {
                int px = warn.col() * ts;
                int py = yOff + warn.row() * ts;
                g.setColor(new Color(0xF5, 0x9E, 0x0B, 85));
                g.fillRect(px, py, ts, ts);
                g.drawImage(sprites.getWarningSign(), px, py, null);
            }
            for (Position beam : boss.getActiveAttackTiles()) {
                int px = beam.col() * ts;
                int py = yOff + beam.row() * ts;
                g.setColor(new Color(0x22, 0xD3, 0xEE, 165));
                g.fillRect(px + 4, py + 4, ts - 8, ts - 8);
                g.setColor(UiTheme.PRIMARY_TEXT);
                g.drawRect(px + 6, py + 6, ts - 12, ts - 12);
            }
        }

        for (PowerUp pu : game.getPowerUps().getAll()) {
            if (pu.isActive()) {
                Position p = pu.getPosition();
                g.drawImage(sprites.getPowerUpSprite(pu.getType()), p.col() * ts, yOff + p.row() * ts, null);
            }
        }

        for (Bomb bomb : game.getBombs().getAll()) {
            if (bomb.isActive()) {
                Position p = bomb.getPosition();
                BombType bType = (bomb instanceof PumpedBomb)
                        ? BombType.PUMPED
                        : (bomb instanceof RemoteBomb ? BombType.REMOTE : BombType.NORMAL);
                int bTick = (bomb instanceof TimedBomb tb && tb.getFuseTime() <= 1.0)
                        ? animTick * 2
                        : animTick;
                g.drawImage(sprites.getBombSprite(bType, bTick), p.col() * ts, yOff + p.row() * ts, null);
            }
        }

        for (Explosion exp : game.getExplosions().getAll()) {
            if (!exp.isActive()) {
                continue;
            }
            Position center = exp.getPosition();
            List<Position> area = exp.getBlastArea(map);
            for (Position cell : area) {
                boolean isCenter = cell.equals(center);
                boolean horizontal = cell.row() == center.row();
                g.drawImage(
                        sprites.getExplosionSprite(isCenter, horizontal),
                        cell.col() * ts,
                        yOff + cell.row() * ts,
                        null
                );
            }
        }

        for (Enemy enemy : game.getEnemies().getAll()) {
            if (!enemy.isActive()) {
                continue;
            }
            Position p = enemy.getPosition();
            int px = p.col() * ts;
            int py = yOff + p.row() * ts;
            if (enemy instanceof NormalEnemy ne) {
                g.drawImage(sprites.getNormalEnemySprite(ne.getDirection(), ne.isChaser(), animTick), px, py, null);
            } else if (enemy instanceof BossEnemy be) {
                g.drawImage(sprites.getBossSprite(be.getName()), px, py, null);
                if (be.isVulnerable()) {
                    g.setColor(UiTheme.CYAN_REACTOR);
                    g.setStroke(new BasicStroke(2f));
                    g.drawRect(px + 2, py + 2, ts - 4, ts - 4);
                }
            }
        }

        if (!player.isDead()) {
            Position p = player.getPosition();
            g.drawImage(
                    sprites.getPlayerSprite(player.getDirection(), player.isInvulnerable(), animTick),
                    p.col() * ts,
                    yOff + p.row() * ts,
                    null
            );
        }
    }

    private void drawPauseModal(Graphics2D g) {
        g.setColor(new Color(0x09, 0x0D, 0x14, 195));
        g.fillRect(0, UiTheme.HUD_HEIGHT, getWidth(), UiTheme.BOARD_HEIGHT);

        int boxW = 330;
        int boxH = 260;
        int boxX = (getWidth() - boxW) / 2;
        int boxY = 148;

        g.setColor(UiTheme.STEEL_PANEL);
        g.fillRect(boxX, boxY, boxW, boxH);
        g.setColor(UiTheme.CYAN_REACTOR);
        g.setStroke(new BasicStroke(2f));
        g.drawRect(boxX, boxY, boxW, boxH);

        g.setFont(UiTheme.TITLE_FONT);
        g.setColor(UiTheme.PRIMARY_TEXT);
        UiTheme.drawCenteredString(g, "PAUSED", getWidth() / 2, boxY + 44);

        for (int i = 0; i < PAUSE_LABELS.length; i++) {
            UiTheme.drawActionButton(g, pauseButtons[i], PAUSE_LABELS[i], i == pauseSelection, i == pauseHovered);
        }
    }
}
