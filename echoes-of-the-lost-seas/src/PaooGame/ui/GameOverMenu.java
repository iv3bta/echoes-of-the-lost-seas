package PaooGame.ui;

import PaooGame.graphics.Assets;
import PaooGame.input.MouseManager;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei GameOverMenu in arhitectura jocului
 */
public class GameOverMenu {
    private static final int FRAME_X = 300;
    private static final int FRAME_Y = 150;
    private static final int FRAME_WIDTH = 600;
    private static final int FRAME_HEIGHT = 440;

    private MenuButton replayButton;
    private MenuButton homeButton;

    public GameOverMenu() {
        createButtons();
    }

    private void createButtons() {
        int buttonWidth = 430;
        int buttonHeight = 76;

        int buttonX = FRAME_X + (FRAME_WIDTH - buttonWidth) / 2 - 5;

        int firstButtonY = FRAME_Y + 160;
        int buttonSpacing = 82;

        replayButton = new MenuButton(
                buttonX,
                firstButtonY,
                buttonWidth,
                buttonHeight,
                Assets.gameOverReplayButtonNormal,
                Assets.gameOverReplayButtonPressed
        );

        homeButton = new MenuButton(
                buttonX,
                firstButtonY + buttonSpacing,
                buttonWidth,
                buttonHeight,
                Assets.gameOverHomeButtonNormal,
                Assets.gameOverHomeButtonPressed
        );
    }
    public void update(MouseManager mouseManager, boolean singleClick) {
        replayButton.update(mouseManager, singleClick);
        homeButton.update(mouseManager, singleClick);
    }

    public void draw(Graphics g) {
        if (Assets.gameOverFrame != null) {
            g.drawImage(
                    Assets.gameOverFrame,
                    FRAME_X,
                    FRAME_Y,
                    FRAME_WIDTH,
                    FRAME_HEIGHT,
                    null
            );
        }

        drawButton(g, Assets.gameOverReplayButtonNormal, Assets.gameOverReplayButtonPressed, replayButton);
        drawButton(g, Assets.gameOverHomeButtonNormal, Assets.gameOverHomeButtonPressed, homeButton);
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

    public boolean isReplayClicked() {
        return replayButton.isClicked();
    }

    public boolean isHomeClicked() {
        return homeButton.isClicked();
    }
}