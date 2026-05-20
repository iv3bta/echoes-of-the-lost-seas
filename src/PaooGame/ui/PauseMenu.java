package PaooGame.ui;

import PaooGame.graphics.Assets;
import PaooGame.input.MouseManager;

import java.awt.Graphics;

/**
 * @brief Descrie rolul clasei PauseMenu in arhitectura jocului
 */
public class PauseMenu {
    private static final int FRAME_X = 360;
    private static final int FRAME_Y = 75;
    private static final int FRAME_WIDTH = 560;
    private static final int FRAME_HEIGHT = 545;

    private MenuButton resumeButton;
    private MenuButton replayButton;
    private MenuButton saveButton;
    private MenuButton homeButton;

    public PauseMenu() {
        createButtons();
    }

    private void createButtons() {
        int buttonX = 455;
        int buttonWidth = 370;
        int buttonHeight = 54;

        int firstButtonY = 255;
        int buttonSpacing = 66;

        resumeButton = new MenuButton(
                buttonX,
                firstButtonY,
                buttonWidth,
                buttonHeight,
                Assets.resumeButtonNormal,
                Assets.resumeButtonPressed
        );

        replayButton = new MenuButton(
                buttonX,
                firstButtonY + buttonSpacing,
                buttonWidth,
                buttonHeight,
                Assets.replayButtonNormal,
                Assets.replayButtonPressed
        );

        saveButton = new MenuButton(
                buttonX,
                firstButtonY + 2 * buttonSpacing,
                buttonWidth,
                buttonHeight,
                Assets.saveButtonNormal,
                Assets.saveButtonPressed
        );

        homeButton = new MenuButton(
                buttonX,
                firstButtonY + 3 * buttonSpacing,
                buttonWidth,
                52,
                Assets.homeButtonNormal,
                Assets.homeButtonPressed
        );
    }

    public void update(MouseManager mouseManager, boolean singleClick) {
        resumeButton.update(mouseManager, singleClick);
        replayButton.update(mouseManager, singleClick);
        saveButton.update(mouseManager, singleClick);
        homeButton.update(mouseManager, singleClick);
    }

    public void draw(Graphics g) {
        if (Assets.pauseFrame != null) {
            g.drawImage(
                    Assets.pauseFrame,
                    FRAME_X,
                    FRAME_Y,
                    FRAME_WIDTH,
                    FRAME_HEIGHT,
                    null
            );
        }

        resumeButton.draw(g);
        replayButton.draw(g);
        saveButton.draw(g);
        homeButton.draw(g);
    }

    public boolean isResumeClicked() {
        return resumeButton.isClicked();
    }

    public boolean isReplayClicked() {
        return replayButton.isClicked();
    }

    public boolean isSaveClicked() {
        return saveButton.isClicked();
    }

    public boolean isHomeClicked() {
        return homeButton.isClicked();
    }
}