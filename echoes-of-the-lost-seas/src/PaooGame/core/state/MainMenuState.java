package PaooGame.core.state;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

import PaooGame.core.Game;
import PaooGame.core.GameState;
import PaooGame.graphics.Assets;
import PaooGame.ui.MenuButton;

/**
 * @brief Descrie rolul clasei MainMenuState in arhitectura jocului
 */
public class MainMenuState extends AbstractState {
    private final Map<BufferedImage, int[]> visibleBoundsCache = new HashMap<>();

    public MainMenuState(Game game) {
        super(game);
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    @Override
    public void update() {
        boolean currentLeftPressed = game.mouseManager.isLeftPressed();
        boolean singleClick = currentLeftPressed && !game.previousLeftPressed;

        game.playMenuButton.update(game.mouseManager, singleClick);
        game.continueMenuButton.update(game.mouseManager, singleClick);
        game.optionsMenuButton.update(game.mouseManager, singleClick);
        game.quitMenuButton.update(game.mouseManager, singleClick);

        if (game.playMenuButton.isClicked()) {
            game.setGameState(GameState.LEVEL_SELECT);
        }

        if (game.continueMenuButton.isClicked()) {
            game.loadSavedGame();
        }

        if (game.optionsMenuButton.isClicked()) {
            game.setGameState(GameState.OPTIONS);
        }

        if (game.quitMenuButton.isClicked()) {
            game.StopGame();
            System.exit(0);
        }

        game.previousLeftPressed = currentLeftPressed;
    }

    @Override
    public void draw(Graphics g) {
        if (Assets.menuBackground != null) {
            g.drawImage(Assets.menuBackground, 0, 0, game.wnd.GetWndWidth(), game.wnd.GetWndHeight(), null);
        }

        if (Assets.menuFrame != null) {
            g.drawImage(Assets.menuFrame, 360, 75, 560, 580, null);
        }

        drawMainMenuButton(g, Assets.playButtonNormal, Assets.playButtonPressed, game.playMenuButton);
        drawMainMenuButton(g, Assets.continueButtonNormal, Assets.continueButtonPressed, game.continueMenuButton);
        drawMainMenuButton(g, Assets.optionsButtonNormal, Assets.optionsButtonPressed, game.optionsMenuButton);
        drawMainMenuButton(g, Assets.quitButtonNormal, Assets.quitButtonPressed, game.quitMenuButton);
    }

    private void drawMainMenuButton(Graphics g, BufferedImage normalImage, BufferedImage pressedImage, MenuButton button) {
        if (button == null) {
            return;
        }

        BufferedImage image = button.isHovered() ? pressedImage : normalImage;

        if (image == null) {
            return;
        }

        int[] bounds = getVisibleImageBounds(image);
        g.drawImage(
                image,
                button.getX(),
                button.getY(),
                button.getX() + button.getWidth(),
                button.getY() + button.getHeight(),
                bounds[0],
                bounds[1],
                bounds[2],
                bounds[3],
                null
        );
    }

    private int[] getVisibleImageBounds(BufferedImage image) {
        int[] cachedBounds = visibleBoundsCache.get(image);
        if (cachedBounds != null) {
            return cachedBounds;
        }

        int minX = image.getWidth();
        int minY = image.getHeight();
        int maxX = 0;
        int maxY = 0;
        boolean foundVisiblePixel = false;

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int alpha = (image.getRGB(x, y) >> 24) & 0xff;
                if (alpha > 10) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                    foundVisiblePixel = true;
                }
            }
        }

        int[] bounds = foundVisiblePixel
                ? new int[] {minX, minY, maxX + 1, maxY + 1}
                : new int[] {0, 0, image.getWidth(), image.getHeight()};

        visibleBoundsCache.put(image, bounds);
        return bounds;
    }
}
