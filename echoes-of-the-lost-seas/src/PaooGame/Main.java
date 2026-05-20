package PaooGame;

import PaooGame.core.Game;

/**
 * @brief Descrie rolul clasei Main in arhitectura jocului
 */
public class Main {
    public static void main(String[] args) {
        Game game = new Game("Echoes of the Lost Seas", 1280, 720);
        game.StartGame();
    }
}