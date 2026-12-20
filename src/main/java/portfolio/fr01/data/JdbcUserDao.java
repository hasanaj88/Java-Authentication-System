package portfolio.fr01.data;
import java.sql.*;
import java.util.Optional;
import portfolio.fr01.model.*;
public final class JdbcUserDao implements UserDao {
    private static final String COLUMNS = "id, name, email, role, requested_role";
    public Optional<Credentials> findByEmail(String email) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("SELECT " + COLUMNS + ", password_hash FROM users WHERE email = ?")) {
            p.setString(1, email);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? Optional.of(new Credentials(map(rs), rs.getString("password_hash"))) : Optional.empty();
            }
        }
    }
    public Optional<User> findById(long id) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("SELECT " + COLUMNS + " FROM users WHERE id = ?")) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }
    public boolean create(String name, String email, String hash, Role requested) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("INSERT INTO users (name,email,password_hash,requested_role) VALUES (?,?,?,?)")) {
            p.setString(1, name); p.setString(2, email); p.setString(3, hash); p.setString(4, requested.name());
            return p.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) return false;
            throw e;
        }
    }
    private User map(ResultSet rs) throws SQLException {
        return new User(rs.getLong("id"), rs.getString("name"), rs.getString("email"),
            Role.valueOf(rs.getString("role")), Role.valueOf(rs.getString("requested_role")));
    }
}
