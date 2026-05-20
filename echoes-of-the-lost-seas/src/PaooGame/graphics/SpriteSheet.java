package PaooGame.graphics;

import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei SpriteSheet in arhitectura jocului
 */
public class SpriteSheet {
    private final BufferedImage spriteSheet;
    private final int tileWidth;
    private final int tileHeight;

    public SpriteSheet(BufferedImage spriteSheet, int tileWidth, int tileHeight) {
        if (spriteSheet == null) {
            throw new IllegalArgumentException("SpriteSheet nu poate primi imagine null.");
        }

        if (tileWidth <= 0 || tileHeight <= 0) {
            throw new IllegalArgumentException("Dimensiunile tile-ului trebuie sa fie pozitive.");
        }

        this.spriteSheet = spriteSheet;
        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     * @return rezultatul operatiei sau informatia calculata de metoda
     */
    public BufferedImage crop(int x, int y) {
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Coordonatele pentru crop nu pot fi negative.");
        }

        int pixelX = x * tileWidth;
        int pixelY = y * tileHeight;

        if (pixelX + tileWidth > spriteSheet.getWidth() ||
            pixelY + tileHeight > spriteSheet.getHeight()) {
            throw new IllegalArgumentException("Zona de crop depaseste dimensiunea spritesheet-ului.");
        }

        return spriteSheet.getSubimage(pixelX, pixelY, tileWidth, tileHeight);
    }

    public BufferedImage cropByIndex(int index, int columns) {
        if (index < 0) {
            throw new IllegalArgumentException("Index-ul nu poate fi negativ.");
        }

        if (columns <= 0) {
            throw new IllegalArgumentException("Numarul de coloane trebuie sa fie pozitiv.");
        }

        int x = index % columns;
        int y = index / columns;

        return crop(x, y);
    }
}