package nangorblast.ui;

import nangorblast.bomb.BombType;
import nangorblast.common.Direction;
import nangorblast.map.tile.GateState;
import nangorblast.map.tile.LaserState;
import nangorblast.powerup.PowerUpType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

public final class SpriteManager {
    private static final Logger LOG = LoggerFactory.getLogger(SpriteManager.class);
    private static final SpriteManager INSTANCE = new SpriteManager();

    private final Map<Direction, BufferedImage[]> playerFrames = new EnumMap<>(Direction.class);
    private final Map<Direction, BufferedImage[]> patrolFrames = new EnumMap<>(Direction.class);
    private final Map<Direction, BufferedImage[]> chaseFrames = new EnumMap<>(Direction.class);
    private final Map<PowerUpType, BufferedImage> powerUpIcons = new EnumMap<>(PowerUpType.class);

    private BufferedImage playerInvuln;
    private BufferedImage floorTile;
    private BufferedImage indestructibleWall;
    private BufferedImage destructibleCrate;
    private BufferedImage reinforcedBlock;
    private BufferedImage switchIdle;
    private BufferedImage switchActive;
    private BufferedImage gateClosed;
    private BufferedImage gateOpen;
    private BufferedImage laserInactive;
    private BufferedImage[] laserActiveFrames;
    private BufferedImage[] exitPortalFrames;
    private BufferedImage warningSign;
    private BufferedImage[] normalBombFrames;
    private BufferedImage[] pumpedBombFrames;
    private BufferedImage[] remoteBombFrames;
    private BufferedImage explosionCenter;
    private BufferedImage explosionHorizontal;
    private BufferedImage explosionVertical;
    private BufferedImage bossCerberus;
    private BufferedImage bossAltair;
    private BufferedImage hudHeart;

    private SpriteManager() {
        loadAll();
    }

    public static SpriteManager getInstance() {
        return INSTANCE;
    }

    private void loadAll() {
        BufferedImage playerSheet = loadSheet("/assets/characters/player_deeper.png");
        BufferedImage patrolSheet = loadSheet("/assets/characters/enemy_patrol.png");
        BufferedImage chaseSheet = loadSheet("/assets/characters/enemy_chase.png");
        BufferedImage fortressSheet = loadSheet("/assets/tiles/fortress_tileset.png");
        BufferedImage industrialSheet = loadSheet("/assets/tiles/industrial_sheet.png");
        BufferedImage cratesSheet = loadSheet("/assets/tiles/crates.png");
        BufferedImage switchSheet = loadSheet("/assets/tiles/switch_button.png");
        BufferedImage laserSheet = loadSheet("/assets/tiles/laser_trap.png");
        BufferedImage portalSheet = loadSheet("/assets/tiles/exit_portal.png");
        BufferedImage doodadsSheet = loadSheet("/assets/tiles/doodads.png");
        BufferedImage bombsSheet = loadSheet("/assets/items/bombs_explosion.png");
        BufferedImage remoteSheet = loadSheet("/assets/items/remote_orb.png");
        BufferedImage powerUpSheet = loadSheet("/assets/items/powerups.png");

        loadDirectionalFrames(playerFrames, playerSheet, "P");
        loadDirectionalFrames(patrolFrames, patrolSheet, "E");
        loadDirectionalFrames(chaseFrames, chaseSheet, "C");
        playerInvuln = sliceScaled(playerSheet, 0, 7, UiTheme.TILE_SIZE, "P*");

        floorTile = darkenFloor(sliceScaled(industrialSheet, 3, 0, UiTheme.TILE_SIZE, "."));
        indestructibleWall = sliceScaled(fortressSheet, 2, 3, UiTheme.TILE_SIZE, "#");
        destructibleCrate = sliceScaled(cratesSheet, 2, 2, UiTheme.TILE_SIZE, "D");
        reinforcedBlock = sliceScaled(industrialSheet, 2, 6, UiTheme.TILE_SIZE, "R");

        switchIdle = sliceScaled(switchSheet, 0, 0, UiTheme.TILE_SIZE, "S");
        switchActive = sliceScaled(switchSheet, 1, 0, UiTheme.TILE_SIZE, "s");

        gateClosed = sliceScaled(industrialSheet, 9, 9, UiTheme.TILE_SIZE, "G");
        gateOpen = buildOpenGateFrame(gateClosed);

        laserInactive = sliceScaled(laserSheet, 0, 6, UiTheme.TILE_SIZE, "l");
        laserActiveFrames = new BufferedImage[]{
                sliceScaled(laserSheet, 0, 2, UiTheme.TILE_SIZE, "L"),
                sliceScaled(laserSheet, 1, 2, UiTheme.TILE_SIZE, "L")
        };

        exitPortalFrames = new BufferedImage[6];
        for (int i = 0; i < 6; i++) {
            exitPortalFrames[i] = sliceScaled(portalSheet, i, 0, UiTheme.TILE_SIZE, "X");
        }

        warningSign = sliceScaled(doodadsSheet, 4, 1, UiTheme.TILE_SIZE, "!");

        normalBombFrames = new BufferedImage[]{
                sliceScaled(bombsSheet, 11, 15, UiTheme.TILE_SIZE, "B1"),
                sliceScaled(bombsSheet, 11, 16, UiTheme.TILE_SIZE, "B2")
        };
        pumpedBombFrames = new BufferedImage[]{
                badgeTinted(sliceScaled(bombsSheet, 4, 18, UiTheme.TILE_SIZE, "PB"), new Color(0xEF, 0x44, 0x44, 150)),
                badgeTinted(sliceScaled(bombsSheet, 7, 18, UiTheme.TILE_SIZE, "PB"), new Color(0xF5, 0x9E, 0x0B, 170))
        };
        remoteBombFrames = new BufferedImage[]{
                sliceScaled(remoteSheet, 0, 0, UiTheme.TILE_SIZE, "RB"),
                sliceScaled(remoteSheet, 2, 0, UiTheme.TILE_SIZE, "RB")
        };

        explosionCenter = sliceScaled(bombsSheet, 2, 18, UiTheme.TILE_SIZE, "*");
        explosionHorizontal = sliceScaled(bombsSheet, 1, 18, UiTheme.TILE_SIZE, "-");
        explosionVertical = sliceScaled(bombsSheet, 14, 14, UiTheme.TILE_SIZE, "|");

        bossCerberus = badgeTinted(sliceScaled(industrialSheet, 2, 9, UiTheme.TILE_SIZE, "CB"), new Color(0xF5, 0x9E, 0x0B, 140));
        bossAltair = badgeTinted(sliceScaled(industrialSheet, 10, 10, UiTheme.TILE_SIZE, "AL"), new Color(0x22, 0xD3, 0xEE, 150));

        PowerUpType[] types = PowerUpType.values();
        for (int i = 0; i < types.length; i++) {
            powerUpIcons.put(types[i], sliceScaled(powerUpSheet, i, 0, UiTheme.TILE_SIZE, types[i].name().substring(0, 1)));
        }
        hudHeart = sliceScaled(powerUpSheet, 4, 0, 24, "H");
    }

    private void loadDirectionalFrames(Map<Direction, BufferedImage[]> dest, BufferedImage sheet, String fallbackLabel) {
        Direction[] rowOrder = {Direction.DOWN, Direction.UP, Direction.LEFT, Direction.RIGHT};
        for (int r = 0; r < rowOrder.length; r++) {
            BufferedImage[] frames = new BufferedImage[4];
            for (int c = 0; c < 4; c++) {
                frames[c] = sliceScaled(sheet, c, r, UiTheme.TILE_SIZE, fallbackLabel);
            }
            dest.put(rowOrder[r], frames);
        }
    }

    private BufferedImage loadSheet(String resourcePath) {
        try (InputStream in = getClass().getResourceAsStream(resourcePath)) {
            if (in == null) {
                LOG.warn("Missing sprite resource: {}", resourcePath);
                return null;
            }
            return ImageIO.read(in);
        } catch (Exception e) {
            LOG.warn("Failed reading sprite resource {}: {}", resourcePath, e.getMessage());
            return null;
        }
    }

    private BufferedImage sliceScaled(BufferedImage sheet, int col, int row, int targetSize, String fallbackLabel) {
        if (sheet == null || (col + 1) * 16 > sheet.getWidth() || (row + 1) * 16 > sheet.getHeight()) {
            return createPlaceholder(targetSize, fallbackLabel);
        }
        BufferedImage sub = sheet.getSubimage(col * 16, row * 16, 16, 16);
        BufferedImage scaled = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(sub, 0, 0, targetSize, targetSize, null);
        g.dispose();
        return scaled;
    }

    private static BufferedImage darkenFloor(BufferedImage base) {
        BufferedImage out = new BufferedImage(base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(base, 0, 0, null);
        g.setColor(new Color(0x0B, 0x10, 0x1B, 175));
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.setColor(new Color(0x1E, 0x29, 0x3B, 90));
        g.drawRect(0, 0, out.getWidth() - 1, out.getHeight() - 1);
        g.dispose();
        return out;
    }

    private static BufferedImage buildOpenGateFrame(BufferedImage closedGate) {
        int s = closedGate.getWidth();
        BufferedImage out = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(closedGate, 0, 0, 6, s, 0, 0, 6, s, null);
        g.drawImage(closedGate, s - 6, 0, s, s, s - 6, 0, s, s, null);
        g.setColor(new Color(0x22, 0xD3, 0xEE, 120));
        g.drawRect(1, 1, s - 3, s - 3);
        g.dispose();
        return out;
    }

    private static BufferedImage badgeTinted(BufferedImage sprite, Color rimColor) {
        int s = sprite.getWidth();
        BufferedImage out = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setColor(rimColor);
        g.setStroke(new BasicStroke(2f));
        g.drawOval(4, 4, s - 8, s - 8);
        g.drawImage(sprite, 0, 0, null);
        g.dispose();
        return out;
    }

    private static BufferedImage createPlaceholder(int size, String text) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(UiTheme.STEEL_PANEL);
        g.fillRect(0, 0, size, size);
        g.setColor(UiTheme.AMBER_HAZARD);
        g.drawRect(1, 1, size - 3, size - 3);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(10, size / 3)));
        UiTheme.drawCenteredString(g, text, size / 2, size / 2 + 4);
        g.dispose();
        return img;
    }

    public BufferedImage getFloorTile() {
        return floorTile;
    }

    public BufferedImage getIndestructibleWall() {
        return indestructibleWall;
    }

    public BufferedImage getDestructibleCrate() {
        return destructibleCrate;
    }

    public BufferedImage getReinforcedBlock() {
        return reinforcedBlock;
    }

    public BufferedImage getSwitchSprite(boolean active) {
        return active ? switchActive : switchIdle;
    }

    public BufferedImage getGateSprite(GateState state) {
        return state == GateState.OPEN ? gateOpen : gateClosed;
    }

    public BufferedImage getLaserSprite(LaserState state, int animTick) {
        return switch (state) {
            case INACTIVE -> laserInactive;
            case WARNING -> (animTick % 2 == 0) ? warningSign : laserInactive;
            case ACTIVE -> laserActiveFrames[animTick % laserActiveFrames.length];
        };
    }

    public BufferedImage getExitSprite(boolean unlocked, int animTick) {
        return unlocked ? exitPortalFrames[animTick % exitPortalFrames.length] : exitPortalFrames[5];
    }

    public BufferedImage getWarningSign() {
        return warningSign;
    }

    public BufferedImage getPlayerSprite(Direction dir, boolean invulnerable, int animTick) {
        if (invulnerable && (animTick % 2 == 1)) {
            return playerInvuln;
        }
        BufferedImage[] frames = playerFrames.getOrDefault(dir, playerFrames.get(Direction.DOWN));
        return frames[animTick % frames.length];
    }

    public BufferedImage getNormalEnemySprite(Direction dir, boolean chaser, int animTick) {
        Map<Direction, BufferedImage[]> bank = chaser ? chaseFrames : patrolFrames;
        BufferedImage[] frames = bank.getOrDefault(dir, bank.get(Direction.DOWN));
        return frames[animTick % frames.length];
    }

    public BufferedImage getBossSprite(String bossName) {
        return "ALTAIR".equals(bossName) ? bossAltair : bossCerberus;
    }

    public BufferedImage getBombSprite(BombType type, int animTick) {
        BufferedImage[] frames = switch (type) {
            case NORMAL -> normalBombFrames;
            case PUMPED -> pumpedBombFrames;
            case REMOTE -> remoteBombFrames;
        };
        return frames[animTick % frames.length];
    }

    public BufferedImage getExplosionSprite(boolean center, boolean horizontal) {
        if (center) {
            return explosionCenter;
        }
        return horizontal ? explosionHorizontal : explosionVertical;
    }

    public BufferedImage getPowerUpSprite(PowerUpType type) {
        return powerUpIcons.get(type);
    }

    public BufferedImage getHudHeart() {
        return hudHeart;
    }
}
