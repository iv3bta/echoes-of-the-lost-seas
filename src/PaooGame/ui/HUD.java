package PaooGame.ui;

import PaooGame.entity.enemy.spirit_boss.SpiritBoss;
import PaooGame.entity.player.Player;
import PaooGame.graphics.Assets;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

/**
 * @brief Deseneaza informatiile esentiale ale jucatorului peste scena de joc
 */
public class HUD {
    private static final int START_X = 20;
    private static final int START_Y = 30;
    private static final int LINE_HEIGHT = 32;

    private static final int HEART_SIZE = 28;
    private static final int HEART_SPACING = 34;

    private static final int ITEM_ICON_SIZE = 32;

    private static final int REQUIRED_WOOD = 5;
    private static final int REQUIRED_ROPE = 3;

    private static final int BOSS_BAR_WIDTH = 500;
    private static final int BOSS_BAR_HEIGHT = 18;
    private static final int BOSS_BAR_Y = 25;

    private final Font font;
    private final Font bossFont;

    public HUD() {
        font = new Font("Arial", Font.BOLD, 20);
        bossFont = new Font("Arial", Font.BOLD, 16);
    }

    /**
     * @brief Deseneaza o parte importanta a scenei sau a interfetei
     * @param g contextul grafic pe care se deseneaza elementul
     * @param player jucatorul folosit pentru interactiuni sau urmarire
     * @param currentLevel valoarea folosita de metoda in logica descrisa
     * @param remainingSeconds valoarea folosita de metoda in logica descrisa
     * @param level3KeyCollected valoarea folosita de metoda in logica descrisa
     */
    public void draw(Graphics g, Player player, int currentLevel, int remainingSeconds, boolean level3KeyCollected) {
        if (g == null) {
            return;
        }

        g.setColor(Color.WHITE);
        g.setFont(font);

        if (currentLevel != 4) {
            int minutes = remainingSeconds / 60;
            int seconds = remainingSeconds % 60;

            String timeText = String.format("%02d:%02d", minutes, seconds);

            // Afiseaza timpul
            g.drawString(timeText, START_X, START_Y);
        }

        if (player == null) {
            return;
        }


        // Afiseaza inimile
        drawHearts(g, player.getLives());

        if (currentLevel == 3) {
            drawLevel3Key(g, level3KeyCollected);
        }

        if (currentLevel == 1) {
            drawWood(g, player.getWoodCount());
            drawRope(g, player.getRopeCount());
        }
    }

    public void drawBossBar(Graphics g, SpiritBoss boss, int screenWidth) {
        if (g == null || boss == null || !boss.isAlive()) {
            return;
        }

        int barX = (screenWidth - BOSS_BAR_WIDTH) / 2;
        int barY = BOSS_BAR_Y;

        float bossBarPercent = boss.getBossBarPercent();
        int fillWidth = (int) (BOSS_BAR_WIDTH * bossBarPercent);

        Font oldFont = g.getFont();
        Color oldColor = g.getColor();

        g.setFont(bossFont);

        FontMetrics metrics = g.getFontMetrics();
        String bossName = boss.getBossBarName();

        int textX = barX + (BOSS_BAR_WIDTH - metrics.stringWidth(bossName)) / 2;
        int textY = barY - 6;

        g.setColor(Color.WHITE);
        g.drawString(bossName, textX, textY);

        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, barY, BOSS_BAR_WIDTH, BOSS_BAR_HEIGHT);

        g.setColor(Color.CYAN);
        g.fillRect(barX, barY, fillWidth, BOSS_BAR_HEIGHT);

        g.setColor(Color.WHITE);
        g.drawRect(barX, barY, BOSS_BAR_WIDTH, BOSS_BAR_HEIGHT);

        g.setFont(oldFont);
        g.setColor(oldColor);
    }

    private void drawHearts(Graphics g, int lives) {
        int heartsX = START_X;
        int heartsY = START_Y + LINE_HEIGHT - 20;

        for (int i = 0; i < lives; i++) {
            if (Assets.heart != null) {
                g.drawImage(
                        Assets.heart,
                        heartsX + i * HEART_SPACING,
                        heartsY,
                        HEART_SIZE,
                        HEART_SIZE,
                        null
                );
            } else {
                g.drawString("*", heartsX + i * HEART_SPACING, heartsY + HEART_SIZE);
            }
        }
    }

    private void drawLevel3Key(Graphics g, boolean level3KeyCollected) {
        int x = START_X;
        int y = START_Y + 2 * LINE_HEIGHT;

        if (Assets.hudKey != null) {
            g.drawImage(
                    Assets.hudKey,
                    x,
                    y - 24,
                    ITEM_ICON_SIZE,
                    ITEM_ICON_SIZE,
                    null
            );
        }

        int keyCount = level3KeyCollected ? 1 : 0;
        g.drawString(keyCount + "/1", x + 42, y);
    }

    private void drawWood(Graphics g, int woodCount) {
        int x = START_X;
        int y = START_Y + 2 * LINE_HEIGHT;

        if (Assets.hudWood != null) {
            g.drawImage(
                    Assets.hudWood,
                    x,
                    y - 24,
                    ITEM_ICON_SIZE,
                    ITEM_ICON_SIZE,
                    null
            );
        }

        g.drawString(woodCount + "/" + REQUIRED_WOOD, x + 42, y);
    }

    private void drawRope(Graphics g, int ropeCount) {
        int x = START_X;
        int y = START_Y + 3 * LINE_HEIGHT;

        if (Assets.hudRope != null) {
            g.drawImage(
                    Assets.hudRope,
                    x,
                    y - 24,
                    ITEM_ICON_SIZE,
                    ITEM_ICON_SIZE,
                    null
            );
        }

        g.drawString(ropeCount + "/" + REQUIRED_ROPE, x + 42, y);
    }
}