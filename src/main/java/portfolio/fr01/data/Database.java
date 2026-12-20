package portfolio.fr01.data;
import java.sql.*;
public final class Database {
    private Database() {}
    public static Connection connect() throws SQLException {
        String url = required("FR01_DB_URL");
        String user = required("FR01_DB_USER");
        String password = required("FR01_DB_PASSWORD");
        return DriverManager.getConnection(url, user, password);
    }
    private static String required(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new SQLException("Database configuration missing.");
        return value;
    }
}
