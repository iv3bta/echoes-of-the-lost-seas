package PaooGame.tile;

import PaooGame.graphics.Assets;

/**
 * @brief Descrie rolul clasei GroundTile in arhitectura jocului
 */
public class GroundTile extends Tile {

    public GroundTile(int id) {
        super(Assets.getGroundTile(id), id);
    }

    @Override
    public boolean IsSolid() {
        return true;
    }
}