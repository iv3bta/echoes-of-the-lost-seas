package PaooGame.core.state;

import java.awt.Graphics;

import PaooGame.core.Game;
import PaooGame.core.GameState;

/**
 * @brief Descrie rolul clasei LevelSelectState in arhitectura jocului
 */
public class LevelSelectState extends AbstractState {
    public LevelSelectState(Game game) { super(game); }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    @Override
    public void update() {
        boolean currentLeftPressed = game.mouseManager.isLeftPressed();
        boolean singleClick = currentLeftPressed && !game.previousLeftPressed;

        game.levelSelectMenu.update(game.mouseManager, singleClick);

        if (game.levelSelectMenu.isBackClicked()) {
            game.setGameState(GameState.MAIN_MENU);
        }
        if (game.levelSelectMenu.isLevel1Clicked()) {
            game.setGameState(GameState.STORY_LEVEL_1);
        }
        if (game.levelSelectMenu.isLevel2Clicked()) {
            game.startLevel(2);
        }
        if (game.levelSelectMenu.isLevel3Clicked()) {
            game.startLevel(3);
        }
        if (game.levelSelectMenu.isLevel4Clicked()) {
            game.startLevel(4);
        }

        game.previousLeftPressed = currentLeftPressed;
    }

    @Override
    public void draw(Graphics g) {
        game.levelSelectMenu.draw(g, game.wnd);
    }
}
