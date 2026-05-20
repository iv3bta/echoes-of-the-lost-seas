package PaooGame.core.state;

import PaooGame.core.Game;

/**
 * @brief Baza comuna pentru starile jocului, pastrand referinta catre instanta principala
 */
public abstract class AbstractState implements State {
    protected final Game game;

    protected AbstractState(Game game) {
        this.game = game;
    }
}
