package PaooGame.core.state;

import java.awt.Graphics;

import PaooGame.core.Game;
import PaooGame.core.GameState;

/**
 * @brief Descrie rolul clasei OptionsState in arhitectura jocului
 */
public class OptionsState extends AbstractState {
    public OptionsState(Game game) { super(game); }

    @Override
    public void update() {
        GameState nextState = game.optionsMenu.update(game.mouseManager, game.keyManager, game.audioManager);
        if (nextState != game.getGameState()) {
            game.setGameState(nextState);
        }
    }

    @Override
    public void draw(Graphics g) {
        game.optionsMenu.draw(g);
    }
}
