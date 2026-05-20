package PaooGame.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * @brief Configureaza conexiunea si schema bazei de date locale
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:game_save.db";

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * @brief Gestioneaza persistenta datelor si transformarea lor intre joc si stocarea locala
     */
    public static void initDatabase() {
        String sql = """
                CREATE TABLE IF NOT EXISTS save_game (
                    id INTEGER PRIMARY KEY CHECK (id = 1),
                    level INTEGER NOT NULL,
                    player_x REAL NOT NULL,
                    player_y REAL NOT NULL,
                    lives INTEGER NOT NULL,
                    wood INTEGER NOT NULL,
                    rope INTEGER NOT NULL,
                    remaining_time INTEGER NOT NULL,
                    score INTEGER NOT NULL,
                    saved_at TEXT DEFAULT CURRENT_TIMESTAMP
                );
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
