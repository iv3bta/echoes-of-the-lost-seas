package PaooGame.tile;

import java.awt.image.BufferedImage;

/**
 * @brief Dala interactiva ce poate fi colectata si eliminata din harta
 */
public class CollectibleTile extends Tile {

    public CollectibleTile(BufferedImage image, int id) {
        super(image, id);
    }

    @Override
    public boolean IsSolid() {
        return false;
    }

    @Override
    public boolean isCollectible() {
        return true;
    }
}