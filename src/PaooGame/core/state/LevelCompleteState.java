package PaooGame.core.state;

import java.awt.Graphics;

import PaooGame.core.Game;
import PaooGame.core.GameState;

/**
 * @brief Descrie rolul clasei LevelCompleteState in arhitectura jocului
 */
public class LevelCompleteState extends OverlayState {
    public LevelCompleteState(Game game) { super(game); }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    @Override
    public void update() {
        if (game.mouseManager == null) {
            return;
        }

        boolean currentLeftPressed = game.mouseManager.isLeftPressed();
        boolean singleClick = currentLeftPressed && !game.previousLeftPressed;
        int width = game.wnd.GetWndWidth();
        int height = game.wnd.GetWndHeight();

        game.levelCompleteMenu.update(game.mouseManager, singleClick, width, height);

        if (game.levelCompleteMenu.isNextClicked()) {
            game.loadNextLevelAfterComplete();
            game.previousLeftPressed = currentLeftPressed;
            return;
        }

        if (game.levelCompleteMenu.isHomeClicked()) {
            game.setGameState(GameState.MAIN_MENU);
            game.previousLeftPressed = currentLeftPressed;
            return;
        }

        game.previousLeftPressed = currentLeftPressed;
    }

    @Override
    public void draw(Graphics g) {
        int width = game.wnd.GetWndWidth();
        int height = game.wnd.GetWndHeight();
        drawBlurredGameplay(g, 0.25f);
        game.levelCompleteMenu.draw(g, width, height);
    }
}
