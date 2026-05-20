package PaooGame.core.state;

import java.awt.Graphics;

import PaooGame.core.Game;
import PaooGame.core.GameState;

/**
 * @brief Descrie rolul clasei GameOverState in arhitectura jocului
 */
public class GameOverState extends OverlayState {
    public GameOverState(Game game) { super(game); }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    @Override
    public void update() {
        boolean currentLeftPressed = game.mouseManager.isLeftPressed();
        boolean singleClick = currentLeftPressed && !game.previousLeftPressed;

        game.gameOverMenu.update(game.mouseManager, singleClick);

        if (game.gameOverMenu.isReplayClicked()) {
            game.resetCurrentLevel();
            game.previousLeftPressed = currentLeftPressed;
            return;
        }

        if (game.gameOverMenu.isHomeClicked()) {
            game.setGameState(GameState.MAIN_MENU);
            game.previousLeftPressed = currentLeftPressed;
            return;
        }

        game.previousLeftPressed = currentLeftPressed;
    }

    @Override
    public void draw(Graphics g) {
        drawBlurredGameplay(g, 0.45f);
        game.gameOverMenu.draw(g);
    }
}
