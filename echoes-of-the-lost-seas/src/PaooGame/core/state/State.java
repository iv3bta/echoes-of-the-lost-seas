package PaooGame.core.state;

import java.awt.Graphics;

/**
 * @brief Contractul comun pentru starile jocului
 */
public interface State {
    void update();
    void draw(Graphics g);
    default void onEnter() {}
    default void onExit() {}
}
