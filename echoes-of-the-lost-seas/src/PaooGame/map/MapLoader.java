package PaooGame.map;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Incarca harta din fisiere externe si construieste obiectele folosite in joc
 */
public class MapLoader {
    private static final long FLIPPED_HORIZONTALLY_FLAG = 0x80000000L;
    private static final long FLIPPED_VERTICALLY_FLAG = 0x40000000L;
    private static final long FLIPPED_DIAGONALLY_FLAG = 0x20000000L;

    /**
     * @brief Gestioneaza persistenta datelor si transformarea lor intre joc si stocarea locala
     * @param path calea fisierului din care se incarca datele
     * @return rezultatul operatiei sau informatia calculata de metoda
     */
    public static int[][] loadMap(String path) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Path-ul hartii este null sau gol.");
        }

        List<int[]> rows = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                rows.add(parseRow(line));
            }
        } catch (IOException e) {
            throw new RuntimeException("Eroare la incarcarea hartii: " + path, e);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Fisierul hartii contine valori invalide: " + path, e);
        }

        return rows.toArray(new int[rows.size()][]);
    }

    private static int[] parseRow(String line) {
        String[] tokens = line.split(",");
        int[] row = new int[tokens.length];

        for (int i = 0; i < tokens.length; i++) {
            row[i] = parseTileId(tokens[i].trim());
        }

        return row;
    }

    private static int parseTileId(String token) {
        int value = Integer.parseInt(token);

        if (value == -1) {
            return -1;
        }

        if (value >= 0) {
            return value;
        }

        long rawGid = value & 0xFFFFFFFFL;
        long cleanGid = rawGid
                & ~FLIPPED_HORIZONTALLY_FLAG
                & ~FLIPPED_VERTICALLY_FLAG
                & ~FLIPPED_DIAGONALLY_FLAG;

        if (cleanGid == 0) {
            return -1;
        }

        return (int) cleanGid - 1;
    }
}