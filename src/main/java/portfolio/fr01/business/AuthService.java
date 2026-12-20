package portfolio.fr01.business;
import java.sql.SQLException;
import java.util.*;
import java.util.regex.Pattern;
import portfolio.fr01.data.UserDao;
import portfolio.fr01.model.*;
import portfolio.fr01.security.PasswordHasher;
public final class AuthService {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:[.][A-Za-z0-9-]+)+$");
    private final UserDao dao;
    private final String dummyHash = PasswordHasher.hash(UUID.randomUUID().toString());
    public AuthService(UserDao dao) { this.dao = dao; }
    public Optional<User> login(String email, String password) throws SQLException {
        String normalized = normalizeEmail(email);
        if (normalized == null || password == null || password.length() > 128) return Optional.empty();
        var found = dao.findByEmail(normalized);
        boolean valid = PasswordHasher.verify(password, found.map(UserDao.Credentials::passwordHash).orElse(dummyHash));
        return valid ? found.map(UserDao.Credentials::user) : Optional.empty();
    }
    public boolean register(String name, String email, String password, String confirm, String requested) throws SQLException {
        String normalized = normalizeEmail(email);
        if (name == null || name.strip().isEmpty() || name.strip().length() > 100 || normalized == null ||
            password == null || password.length() < 15 || password.length() > 128 || !password.equals(confirm))
            throw new IllegalArgumentException("Provide a valid name and email, matching passwords of 15–128 characters, and an account type.");
        Role role;
        try { role = Role.valueOf(requested); }
        catch (IllegalArgumentException | NullPointerException ex) { throw new IllegalArgumentException("Select a valid account type."); }
        return dao.create(name.strip(), normalized, PasswordHasher.hash(password), role);
    }
    public Optional<User> currentUser(long id) throws SQLException { return dao.findById(id); }
    private static String normalizeEmail(String email) {
        if (email == null) return null;
        String s = email.strip().toLowerCase(Locale.ROOT);
        return s.length() <= 254 && EMAIL.matcher(s).matches() ? s : null;
    }
}
