package PaooGame.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @brief Acceseaza baza de date pentru salvarea, incarcarea si stergerea progresului
 */
public class SaveGameDAO {

    /**
     * @brief Gestioneaza persistenta datelor si transformarea lor intre joc si stocarea locala
     * @param saveGame valoarea folosita de metoda in logica descrisa
     */
    public void save(SaveGame saveGame) {
        String sql = """
                INSERT OR REPLACE INTO save_game
                (id, level, player_x, player_y, lives, wood, rope, remaining_time, score)
                VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, saveGame.getLevel());
            statement.setFloat(2, saveGame.getPlayerX());
            statement.setFloat(3, saveGame.getPlayerY());
            statement.setInt(4, saveGame.getLives());
            statement.setInt(5, saveGame.getWood());
            statement.setInt(6, saveGame.getRope());
            statement.setInt(7, saveGame.getRemainingTime());
            statement.setInt(8, saveGame.getScore());

            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Gestioneaza persistenta datelor si transformarea lor intre joc si stocarea locala
     * @return rezultatul operatiei sau informatia calculata de metoda
     */
    public SaveGame load() {
        String sql = """
                SELECT level, player_x, player_y, lives, wood, rope, remaining_time, score
                FROM save_game
                WHERE id = 1;
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (!resultSet.next()) {
                return null;
            }

            return new SaveGame(
                    resultSet.getInt("level"),
                    resultSet.getFloat("player_x"),
                    resultSet.getFloat("player_y"),
                    resultSet.getInt("lives"),
                    resultSet.getInt("wood"),
                    resultSet.getInt("rope"),
                    resultSet.getInt("remaining_time"),
                    resultSet.getInt("score")
            );

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * @brief Gestioneaza persistenta datelor si transformarea lor intre joc si stocarea locala
     * @return rezultatul operatiei sau informatia calculata de metoda
     */
    public boolean hasSave() {
        String sql = "SELECT COUNT(*) FROM save_game WHERE id = 1;";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            return resultSet.next() && resultSet.getInt(1) > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
