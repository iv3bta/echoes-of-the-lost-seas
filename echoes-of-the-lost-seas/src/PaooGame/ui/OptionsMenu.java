package PaooGame.ui;

import PaooGame.audio.AudioManager;
import PaooGame.core.GameState;
import PaooGame.graphics.Assets;
import PaooGame.input.KeyManager;
import PaooGame.input.MouseManager;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei OptionsMenu in arhitectura jocului
 */
public class OptionsMenu {

    private final int screenWidth;
    private final int screenHeight;

    private boolean previousEscapePressed;
    private boolean previousLeftPressed;
    private boolean waitForMouseRelease;

    private boolean musicEnabled;
    private boolean soundEnabled;

    private boolean controlsHovered;
    private boolean backHovered;
    private boolean showControls;

    private static final int FRAME_X = 360;
    private static final int FRAME_Y = 75;
    private static final int FRAME_WIDTH = 560;
    private static final int FRAME_HEIGHT = 580;

    private static final int OPTION_ROW_X = 455;
    private static final int OPTION_ROW_WIDTH = 360;
    private static final int OPTION_ROW_HEIGHT = 70;

    private static final int BUTTON_X = 490;
    private static final int BUTTON_WIDTH = 300;
    private static final int BUTTON_HEIGHT = 62;

    private static final int MUSIC_Y = 260;
    private static final int SOUND_Y = 335;
    private static final int CONTROLS_Y = 410;
    private static final int BACK_Y = 475;

    private static final int TOGGLE_WIDTH = 86;
    private static final int TOGGLE_HEIGHT = 38;
    private static final int TOGGLE_X = 690;

    private static final int MUSIC_TOGGLE_Y_OFFSET = 19;
    private static final int SOUND_TOGGLE_Y_OFFSET = 16;

    private static final Color GOLD = new Color(255, 210, 55);
    private static final Color LIGHT_GOLD = new Color(255, 240, 150);
    private static final Color DARK_GOLD = new Color(105, 55, 0);

    public OptionsMenu(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;

        musicEnabled = true;
        soundEnabled = true;

        controlsHovered = false;
        backHovered = false;
        showControls = false;

        waitForMouseRelease = true;
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     * @param mouseManager valoarea folosita de metoda in logica descrisa
     * @param keyManager valoarea folosita de metoda in logica descrisa
     * @param audioManager valoarea folosita de metoda in logica descrisa
     * @return rezultatul operatiei sau informatia calculata de metoda
     */
    public GameState update(MouseManager mouseManager, KeyManager keyManager, AudioManager audioManager) {
        boolean escapeNow = keyManager != null && keyManager.escape;

        if (escapeNow && !previousEscapePressed) {
            previousEscapePressed = escapeNow;

            if (showControls) {
                showControls = false;
                waitForMouseRelease = true;
                return GameState.OPTIONS;
            }

            waitForMouseRelease = true;
            return GameState.MAIN_MENU;
        }

        previousEscapePressed = escapeNow;

        boolean currentLeftPressed = mouseManager != null && mouseManager.isLeftPressed();

        if (waitForMouseRelease) {
            if (!currentLeftPressed) {
                waitForMouseRelease = false;
            }

            previousLeftPressed = currentLeftPressed;
            return GameState.OPTIONS;
        }

        boolean singleClick = currentLeftPressed && !previousLeftPressed;

        int mouseX = 0;
        int mouseY = 0;

        if (mouseManager != null) {
            mouseX = mouseManager.getMouseX();
            mouseY = mouseManager.getMouseY();
        }

        controlsHovered = !showControls && isInsideRectangle(
                mouseX,
                mouseY,
                BUTTON_X,
                CONTROLS_Y,
                BUTTON_WIDTH,
                BUTTON_HEIGHT
        );

        backHovered = isInsideRectangle(
                mouseX,
                mouseY,
                BUTTON_X,
                BACK_Y,
                BUTTON_WIDTH,
                BUTTON_HEIGHT
        );

        if (singleClick && mouseManager != null) {
            if (showControls) {
                if (backHovered) {
                    showControls = false;
                    waitForMouseRelease = true;
                }

                previousLeftPressed = currentLeftPressed;
                return GameState.OPTIONS;
            }

            if (isInsideMusicToggle(mouseX, mouseY)) {
                musicEnabled = !musicEnabled;

                if (audioManager != null) {
                    audioManager.setMusicEnabled(musicEnabled);

                    if (musicEnabled) {
                        audioManager.playMenuMusic();
                    }
                }
            }

            if (isInsideSoundToggle(mouseX, mouseY)) {
                soundEnabled = !soundEnabled;

                if (audioManager != null) {
                    audioManager.setSoundEffectsEnabled(soundEnabled);
                }
            }

            if (controlsHovered) {
                showControls = true;
                waitForMouseRelease = true;
            }

            if (backHovered) {
                previousLeftPressed = currentLeftPressed;
                waitForMouseRelease = true;
                return GameState.MAIN_MENU;
            }
        }

        previousLeftPressed = currentLeftPressed;
        return GameState.OPTIONS;
    }

    public void draw(Graphics g) {
        if (Assets.menuBackground != null) {
            g.drawImage(Assets.menuBackground, 0, 0, screenWidth, screenHeight, null);
        }

        if (Assets.optionsFrame != null) {
            g.drawImage(Assets.optionsFrame, FRAME_X, FRAME_Y, FRAME_WIDTH, FRAME_HEIGHT, null);
        }

        if (showControls) {
            drawControlsScreen(g);
        } else {
            drawOptionsScreen(g);
        }
    }

    private void drawOptionsScreen(Graphics g) {
        drawMusicRow(g);
        drawSoundRow(g);

        drawToggle(g, musicEnabled, TOGGLE_X, MUSIC_Y + MUSIC_TOGGLE_Y_OFFSET);
        drawToggle(g, soundEnabled, TOGGLE_X, SOUND_Y + SOUND_TOGGLE_Y_OFFSET);

        drawControlsButton(g);
        drawBackButton(g);
    }

    private void drawControlsScreen(Graphics g) {
    drawGoldText(g, "A", FRAME_X + 150, 310, 32);
    drawGoldText(g, "LEFT", FRAME_X + 275, 310, 30);

    drawGoldText(g, "D", FRAME_X + 150, 350, 32);
    drawGoldText(g, "RIGHT", FRAME_X + 275, 350, 30);

    drawGoldText(g, "W", FRAME_X + 150, 400, 32);
    drawGoldText(g, "JUMP", FRAME_X + 275, 400, 30);

    drawGoldText(g, "SPACE", FRAME_X + 105, 450, 30);
    drawGoldText(g, "ATTACK", FRAME_X + 275, 450, 30);

    drawBackButton(g);
}

    private void drawGoldText(Graphics g, String text, int x, int y, int size) {
        Font oldFont = g.getFont();
        Color oldColor = g.getColor();

        g.setFont(new Font("Serif", Font.BOLD, size));

        g.setColor(DARK_GOLD);
        g.drawString(text, x + 3, y + 3);

        g.setColor(LIGHT_GOLD);
        g.drawString(text, x + 1, y + 1);

        g.setColor(GOLD);
        g.drawString(text, x, y);

        g.setFont(oldFont);
        g.setColor(oldColor);
    }

    private void drawMusicRow(Graphics g) {
        drawCroppedImage(
                g,
                Assets.musicLabel,
                OPTION_ROW_X,
                MUSIC_Y,
                OPTION_ROW_WIDTH,
                OPTION_ROW_HEIGHT,
                35,
                525,
                1000,
                820
        );
    }

    private void drawSoundRow(Graphics g) {
        drawCroppedImage(
                g,
                Assets.soundLabel,
                OPTION_ROW_X,
                SOUND_Y,
                OPTION_ROW_WIDTH,
                OPTION_ROW_HEIGHT,
                120,
                300,
                1420,
                690
        );
    }

    private void drawControlsButton(Graphics g) {
        BufferedImage image;

        if (controlsHovered) {
            image = Assets.controlsButtonPressed;
        } else {
            image = Assets.controlsButtonNormal;
        }

        drawCroppedImage(
                g,
                image,
                BUTTON_X,
                CONTROLS_Y,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                130,
                330,
                1400,
                690
        );
    }

    private void drawBackButton(Graphics g) {
        BufferedImage image;

        if (backHovered) {
            image = Assets.optionsBackButtonPressed;
        } else {
            image = Assets.optionsBackButtonNormal;
        }

        drawCroppedImage(
                g,
                image,
                BUTTON_X,
                BACK_Y,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                130,
                330,
                1400,
                690
        );
    }

    private void drawToggle(Graphics g, boolean enabled, int x, int y) {
        BufferedImage toggleImage;

        if (enabled) {
            toggleImage = Assets.toggleOn;
        } else {
            toggleImage = Assets.toggleOff;
        }

        drawImage(g, toggleImage, x, y, TOGGLE_WIDTH, TOGGLE_HEIGHT);
    }

    private void drawImage(Graphics g, BufferedImage image, int x, int y, int width, int height) {
        if (image != null) {
            g.drawImage(image, x, y, width, height, null);
        }
    }

    private void drawCroppedImage(
            Graphics g,
            BufferedImage image,
            int destinationX,
            int destinationY,
            int destinationWidth,
            int destinationHeight,
            int sourceX1,
            int sourceY1,
            int sourceX2,
            int sourceY2
    ) {
        if (image == null) {
            return;
        }

        g.drawImage(
                image,
                destinationX,
                destinationY,
                destinationX + destinationWidth,
                destinationY + destinationHeight,
                sourceX1,
                sourceY1,
                sourceX2,
                sourceY2,
                null
        );
    }

    private boolean isInsideMusicToggle(int mouseX, int mouseY) {
        return isInsideRectangle(
                mouseX,
                mouseY,
                TOGGLE_X,
                MUSIC_Y + MUSIC_TOGGLE_Y_OFFSET,
                TOGGLE_WIDTH,
                TOGGLE_HEIGHT
        );
    }

    private boolean isInsideSoundToggle(int mouseX, int mouseY) {
        return isInsideRectangle(
                mouseX,
                mouseY,
                TOGGLE_X,
                SOUND_Y + SOUND_TOGGLE_Y_OFFSET,
                TOGGLE_WIDTH,
                TOGGLE_HEIGHT
        );
    }

    private boolean isInsideRectangle(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x &&
                mouseX <= x + width &&
                mouseY >= y &&
                mouseY <= y + height;
    }
}