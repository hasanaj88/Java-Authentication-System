package portfolio.fr01.data;
import java.sql.SQLException;
import java.util.Optional;
import portfolio.fr01.model.*;
public interface UserDao {
    record Credentials(User user, String passwordHash) {}
    Optional<Credentials> findByEmail(String email) throws SQLException;
    Optional<User> findById(long id) throws SQLException;
    boolean create(String name, String email, String passwordHash, Role requestedRole) throws SQLException;
}
