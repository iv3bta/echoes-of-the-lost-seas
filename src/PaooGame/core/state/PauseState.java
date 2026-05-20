package PaooGame.core.state;

import java.awt.Graphics;

import PaooGame.core.Game;
import PaooGame.core.GameState;

/**
 * @brief Descrie rolul clasei PauseState in arhitectura jocului
 */
public class PauseState extends OverlayState {
    public PauseState(Game game) { super(game); }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    @Override
    public void update() {
        boolean escapeNow = game.keyManager != null && game.keyManager.escape;

        if (escapeNow && !game.previousEscapePressed) {
            game.setGameState(GameState.GAME);
            game.previousEscapePressed = escapeNow;
            return;
        }

        game.previousEscapePressed = escapeNow;

        boolean currentLeftPressed = game.mouseManager.isLeftPressed();
        boolean singleClick = currentLeftPressed && !game.previousLeftPressed;

        game.pauseMenu.update(game.mouseManager, singleClick);

        if (game.pauseMenu.isResumeClicked()) {
            game.setGameState(GameState.GAME);
        }
        if (game.pauseMenu.isReplayClicked()) {
            game.resetCurrentLevel();
            game.previousLeftPressed = currentLeftPressed;
            return;
        }
        if (game.pauseMenu.isSaveClicked()) {
            game.saveCurrentGame();
        }
        if (game.pauseMenu.isHomeClicked()) {
            game.setGameState(GameState.MAIN_MENU);
        }

        game.previousLeftPressed = currentLeftPressed;
    }

    @Override
    public void draw(Graphics g) {
        drawBlurredGameplay(g, 0.35f);
        game.pauseMenu.draw(g);
    }
}
