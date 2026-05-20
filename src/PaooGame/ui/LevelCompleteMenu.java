package PaooGame.ui;

import PaooGame.graphics.Assets;
import PaooGame.input.MouseManager;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.FontMetrics;
import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei LevelCompleteMenu in arhitectura jocului
 */
public class LevelCompleteMenu {
    private static final int FRAME_WIDTH = 610;
    private static final int FRAME_HEIGHT = 460;

    private static final int BUTTON_WIDTH = 400;
    private static final int BUTTON_HEIGHT = 64;

    private static final Color GOLD = new Color(255, 210, 55);
    private static final Color LIGHT_GOLD = new Color(255, 240, 150);
    private static final Color DARK_GOLD = new Color(105, 55, 0);

    private MenuButton nextButton;
    private MenuButton homeButton;

    private int remainingSeconds;
    private int score;

    public void update(MouseManager mouseManager, boolean singleClick, int screenWidth, int screenHeight) {
        createButtons(screenWidth, screenHeight);

        nextButton.update(mouseManager, singleClick);
        homeButton.update(mouseManager, singleClick);
    }

    public void setResults(int remainingSeconds, int score) {
        this.remainingSeconds = remainingSeconds;
        this.score = score;
    }

    private int getStarsCount() {
        if (remainingSeconds >= 60) {
            return 3;
        }

        if (remainingSeconds >= 30) {
            return 2;
        }

        return 1;
    }

   private void drawStars(Graphics g, int frameX, int frameY) {
        if (Assets.levelCompleteStar == null) {
            return;
        }

        int starsCount = getStarsCount();

        int centerX = frameX + FRAME_WIDTH / 2;

        int smallStarSize = 58;
        int bigStarSize = 72;

        int sideY = frameY + 155;
        int middleY = frameY + 135;

        int spacing = 70;

        int leftX = centerX - spacing - smallStarSize / 2;
        int middleX = centerX - bigStarSize / 2;
        int rightX = centerX + spacing - smallStarSize / 2;

        if (starsCount >= 1) {
            g.drawImage(
                    Assets.levelCompleteStar,
                    leftX,
                    sideY,
                    smallStarSize,
                    smallStarSize,
                    null
            );
        }

        if (starsCount >= 2) {
            g.drawImage(
                    Assets.levelCompleteStar,
                    middleX,
                    middleY,
                    bigStarSize,
                    bigStarSize,
                    null
            );
        }

        if (starsCount >= 3) {
            g.drawImage(
                    Assets.levelCompleteStar,
                    rightX,
                    sideY,
                    smallStarSize,
                    smallStarSize,
                    null
            );
        }
    }

    /**
     * @brief Deseneaza o parte importanta a scenei sau a interfetei
     * @param g contextul grafic pe care se deseneaza elementul
     * @param screenWidth valoarea folosita de metoda in logica descrisa
     * @param screenHeight valoarea folosita de metoda in logica descrisa
     */
    public void draw(Graphics g, int screenWidth, int screenHeight) {
        int frameX = (screenWidth - FRAME_WIDTH) / 2;
        int frameY = (screenHeight - FRAME_HEIGHT) / 2 - 30;

        createButtons(screenWidth, screenHeight);

        if (Assets.levelCompleteFrame != null) {
            g.drawImage(
                    Assets.levelCompleteFrame,
                    frameX,
                    frameY,
                    FRAME_WIDTH,
                    FRAME_HEIGHT,
                    null
            );
        }

        drawStars(g, frameX, frameY);

        drawGoldTextCentered(g, "SCORE: " + score, frameX + FRAME_WIDTH / 2, frameY + 230, 34);

        drawButton(g, Assets.levelCompleteNextButtonNormal, Assets.levelCompleteNextButtonPressed, nextButton);
        drawButton(g, Assets.levelCompleteHomeButtonNormal, Assets.levelCompleteHomeButtonPressed, homeButton);
    }
   
    private void drawGoldTextCentered(Graphics g, String text, int centerX, int y, int size) {
        Font oldFont = g.getFont();
        Color oldColor = g.getColor();

        Font font = new Font("Serif", Font.BOLD, size);
        g.setFont(font);

        FontMetrics metrics = g.getFontMetrics(font);
        int x = centerX - metrics.stringWidth(text) / 2;

        // Contur negru gros
        g.setColor(Color.BLACK);
        g.drawString(text, x - 2, y);
        g.drawString(text, x + 2, y);
        g.drawString(text, x, y - 2);
        g.drawString(text, x, y + 2);

        g.drawString(text, x - 2, y - 2);
        g.drawString(text, x + 2, y - 2);
        g.drawString(text, x - 2, y + 2);
        g.drawString(text, x + 2, y + 2);

        // Umbra mai inchisa
        g.setColor(DARK_GOLD);
        g.drawString(text, x + 3, y + 3);

        // Highlight
        g.setColor(LIGHT_GOLD);
        g.drawString(text, x + 1, y + 1);

        // Text principal
        g.setColor(GOLD);
        g.drawString(text, x, y);

        g.setFont(oldFont);
        g.setColor(oldColor);
    }

    private void createButtons(int screenWidth, int screenHeight) {
        int frameX = (screenWidth - FRAME_WIDTH) / 2;
        int frameY = (screenHeight - FRAME_HEIGHT) / 2 - 30;

        int buttonX = frameX + (FRAME_WIDTH - BUTTON_WIDTH) / 2;

        int nextButtonY = frameY + 240;
        int homeButtonY = nextButtonY + 74;

        nextButton = new MenuButton(
                buttonX,
                nextButtonY,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                Assets.levelCompleteNextButtonNormal,
                Assets.levelCompleteNextButtonPressed
        );

        homeButton = new MenuButton(
                buttonX,
                homeButtonY,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                Assets.levelCompleteHomeButtonNormal,
                Assets.levelCompleteHomeButtonPressed
        );
    }

    private void drawButton(Graphics g, BufferedImage normalImage, BufferedImage pressedImage, MenuButton button) {
        if (button == null) {
            return;
        }

        BufferedImage image;

        if (button.isHovered()) {
            image = pressedImage;
        } else {
            image = normalImage;
        }

        if (image == null) {
            return;
        }

        g.drawImage(
                image,
                button.getX(),
                button.getY(),
                button.getWidth(),
                button.getHeight(),
                null
        );
    }

    public boolean isNextClicked() {
        return nextButton != null && nextButton.isClicked();
    }

    public boolean isHomeClicked() {
        return homeButton != null && homeButton.isClicked();
    }
}