package PaooGame.entity.player;

import PaooGame.map.GameMap;
import PaooGame.tile.Tile;

/**
 * @brief Tine evidenta obiectelor colectate de jucator si a conditiilor de progres
 */
public class PlayerInventory {
    private int woodCount;
    private int ropeCount;

    public PlayerInventory() {
        this.woodCount = 0;
        this.ropeCount = 0;
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     * @param map harta pe care se fac verificarile
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     * @param width latimea elementului
     * @param height inaltimea elementului
     */
    public void checkCollectibles(GameMap map, float x, float y, int width, int height) {
        if (map == null) {
            return;
        }

        int leftTile = (int) x / Tile.TILE_WIDTH;
        int rightTile = (int) (x + width - 1) / Tile.TILE_WIDTH;
        int topTile = (int) y / Tile.TILE_HEIGHT;
        int bottomTile = (int) (y + height - 1) / Tile.TILE_HEIGHT;

        for (int tileY = topTile; tileY <= bottomTile; tileY++) {
            for (int tileX = leftTile; tileX <= rightTile; tileX++) {
                if (map.hasWoodAt(tileX, tileY)) {
                    woodCount++;
                    map.collectWood(tileX, tileY);
                    System.out.println("Ai colectat lemn! Total lemn: " + woodCount);
                }

                if (map.hasRopeAt(tileX, tileY)) {
                    ropeCount++;
                    map.collectRope(tileX, tileY);
                    System.out.println("Ai colectat franghie! Total franghie: " + ropeCount);
                }
            }
        }
    }

    public void reset() {
        woodCount = 0;
        ropeCount = 0;
    }

    public void setWoodCount(int woodCount) {
        this.woodCount = Math.max(0, woodCount);
    }

    public void setRopeCount(int ropeCount) {
        this.ropeCount = Math.max(0, ropeCount);
    }

    public int getWoodCount() {
        return woodCount;
    }

    public int getRopeCount() {
        return ropeCount;
    }
}