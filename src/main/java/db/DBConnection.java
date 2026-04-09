package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static DBConnection instance;
    private Connection connection;

    private DBConnection() throws SQLException, ClassNotFoundException {
        connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/clothfystore?createDatabaseIfNotExist=true&serverTimezone=UTC",
                "root",
                "root"
        );
    }

    public Connection getConnection() {
        return connection;
    }

    public static DBConnection getInstance() throws ClassNotFoundException, SQLException {
        // reconnect if connection is closed or null
        if (instance == null || instance.getConnection().isClosed()) {
            instance = new DBConnection();
        }
        return instance;
    }
}
