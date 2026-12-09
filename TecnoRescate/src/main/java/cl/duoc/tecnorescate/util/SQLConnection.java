
package cl.duoc.tecnorescate.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SQLConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/tecnorescate";
    private static final String USER = "tecnorescate";
    private static final String PASSWORD = "TecnoRescate2026!";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
