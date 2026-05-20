package PaooGame.graphics;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * @brief Descrie rolul clasei ImageLoader in arhitectura jocului
 */
public class ImageLoader {

    /**
     * @brief Gestioneaza persistenta datelor si transformarea lor intre joc si stocarea locala
     * @param path calea fisierului din care se incarca datele
     * @return rezultatul operatiei sau informatia calculata de metoda
     */
    public static BufferedImage LoadImage(String path) {
        if (path == null || path.isEmpty()) {
            System.out.println("Path imagine invalid: " + path);
            return null;
        }

        File imageFile = new File(path);

        if (!imageFile.exists()) {
            System.out.println("Nu gasesc fisierul: " + path);
            return null;
        }

        try {
            return ImageIO.read(imageFile);
        } catch (IOException e) {
            System.out.println("Eroare la incarcarea imaginii: " + path);
            e.printStackTrace();
            return null;
        }
    }
}