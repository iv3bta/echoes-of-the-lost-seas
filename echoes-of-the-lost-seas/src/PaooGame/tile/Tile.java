package PaooGame.tile;

import PaooGame.graphics.Assets;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * @brief Clasa de baza pentru dalele hartii, inclusiv desenare si proprietati de coliziune
 */
public class Tile {
    private static final int NO_TILES = 400;

    public static final Tile[] tiles = new Tile[NO_TILES];

    public static final int TILE_WIDTH = 24;
    public static final int TILE_HEIGHT = 24;

    protected BufferedImage image;
    protected final int id;

    public Tile(BufferedImage image, int id) {
        this.image = image;
        this.id = id;

        if (id >= 0 && id < tiles.length) {
            tiles[id] = this;
        }
    }

    public static void InitTiles() {
        clearTiles();

        if (Assets.groundTiles == null) {
            return;
        }

        int tileCount = Math.min(Assets.groundTiles.length, tiles.length);

        for (int i = 0; i < tileCount; i++) {
            new GroundTile(i);
        }
    }

    private static void clearTiles() {
        for (int i = 0; i < tiles.length; i++) {
            tiles[i] = null;
        }
    }

    public void Update() {
    }

    public void Draw(Graphics g, int x, int y) {
        if (g == null || image == null) {
            return;
        }

        g.drawImage(image, x, y, TILE_WIDTH, TILE_HEIGHT, null);
    }

    public boolean IsSolid() {
        return false;
    }

    public boolean isCollectible() {
        return false;
    }

    public int GetId() {
        return id;
    }
}