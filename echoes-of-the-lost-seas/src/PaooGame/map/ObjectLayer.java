package PaooGame.map;

import PaooGame.graphics.ImageLoader;
import PaooGame.tile.Tile;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * @brief Retine obiectele speciale citite din harta, cum ar fi spawn-uri, coliziuni sau trigger-e
 */
public class ObjectLayer {
    private final int[][] layer;
    private final BufferedImage image;
    private final int[] targetTileIds;

    public ObjectLayer(String csvPath, String imagePath, int... targetTileIds) {
        this.layer = MapLoader.loadMap(csvPath);
        this.image = ImageLoader.LoadImage(imagePath);
        this.targetTileIds = targetTileIds;

        if (image == null) {
            throw new RuntimeException("Nu s-a putut incarca imaginea: " + imagePath);
        }
    }

    /**
     * @brief Deseneaza o parte importanta a scenei sau a interfetei
     * @param g contextul grafic pe care se deseneaza elementul
     * @param cameraX valoarea folosita de metoda in logica descrisa
     */
    public void Draw(Graphics g, int cameraX) {
        if (g == null || layer == null || image == null) {
            return;
        }

        for (int row = 0; row < layer.length; row++) {
            for (int col = 0; col < layer[row].length; col++) {
                int tileId = layer[row][col];

                if (!matches(tileId)) {
                    continue;
                }

                int drawX = col * Tile.TILE_WIDTH - cameraX;
                int drawY = row * Tile.TILE_HEIGHT - image.getHeight() + Tile.TILE_HEIGHT;

                g.drawImage(image, drawX, drawY, null);
            }
        }
    }

    private boolean matches(int tileId) {
        if (targetTileIds == null || targetTileIds.length == 0) {
            return tileId >= 0;
        }

        for (int id : targetTileIds) {
            if (tileId == id) {
                return true;
            }
        }

        return false;
    }

    public int[][] getLayer() {
        return layer;
    }

    public BufferedImage getImage() {
        return image;
    }
}