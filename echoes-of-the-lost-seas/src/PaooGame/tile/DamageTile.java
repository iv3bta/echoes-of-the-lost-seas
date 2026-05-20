package PaooGame.tile;

import java.awt.image.BufferedImage;

/**
 * @brief Dala care produce damage sau efecte negative la contact
 */
public class DamageTile extends Tile {

    public DamageTile(BufferedImage image, int id) {
        super(image, id);
    }

    @Override
    public boolean IsSolid() {
        return false;
    }

    public boolean doesDamage() {
        return true;
    }
}