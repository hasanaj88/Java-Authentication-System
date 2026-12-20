package portfolio.fr01;
import java.time.*;
import java.util.*;
import java.sql.SQLException;
import portfolio.fr01.model.*;
import portfolio.fr01.data.*;
import portfolio.fr01.business.AuthService;
import portfolio.fr01.security.*;

public final class CoreSelfTest {
    private static int checked;
    static void check(boolean result, String label) {
        if (!result) throw new AssertionError(label);
        System.out.println("PASS: " + label); checked++;
    }
    static final class FakeDao implements UserDao {
        final Map<String,Credentials> users = new HashMap<>();
        public Optional<Credentials> findByEmail(String email) { return Optional.ofNullable(users.get(email)); }
        public Optional<User> findById(long id) { return users.values().stream().map(Credentials::user).filter(u -> u.id()==id).findFirst(); }
        public boolean create(String name,String email,String hash,Role requested) {
            if(users.containsKey(email)) return false;
            users.put(email,new Credentials(new User(users.size()+1,name,email,Role.USER,requested),hash)); return true;
        }
    }
    public static void main(String[] args) throws Exception {
        String password = "synthetic test password";
        String a=PasswordHasher.hash(password), b=PasswordHasher.hash(password);
        check(!a.equals(b),"unique salt");
        check(!a.contains(password),"no plaintext in encoded hash");
        check(PasswordHasher.verify(password,a),"valid password");
        check(!PasswordHasher.verify("wrong password",a),"wrong password denied");
        check(!PasswordHasher.verify(password,"plaintext"),"legacy plaintext denied");
        check(!PasswordHasher.verify(password,a.replace("600000","999999999")),"untrusted iteration count rejected");
        FakeDao dao = new FakeDao();
        AuthService auth = new AuthService(dao);
        check(auth.register("Test User","TEST@example.invalid",password,password,"MAINTAINER"),"register valid account");
        check(dao.users.get("test@example.invalid").user().role()==Role.USER,"requested elevated role not granted");
        check(dao.users.get("test@example.invalid").user().requestedRole()==Role.MAINTAINER,"requested role preserved");
        check(!auth.register("Other","test@example.invalid",password,password,"USER"),"duplicate rejected");
        check(auth.login("test@example.invalid",password).isPresent(),"registered user signs in");
        check(auth.login("test@example.invalid","wrong password").isEmpty(),"wrong credentials denied");
        check(auth.login("missing@example.invalid",password).isEmpty(),"unknown account denied");
        for (String role : new String[]{"ADMIN", "", null}) {
            try { auth.register("Test","x@example.invalid",password,password,role); throw new AssertionError("invalid role accepted"); }
            catch(IllegalArgumentException expected) { check(true,"invalid requested role denied"); }
        }
        try { auth.register("Test","x@example.invalid","short","short","USER"); throw new AssertionError(); }
        catch(IllegalArgumentException expected) { check(true,"short password denied"); }
        try { auth.register("Test","x@example.invalid",password,"different lengthy password","USER"); throw new AssertionError(); }
        catch(IllegalArgumentException expected) { check(true,"mismatched passwords denied"); }
        String token=Tokens.create();
        check(Tokens.match(token,token),"valid CSRF token");
        check(!Tokens.match(token,Tokens.create()),"wrong CSRF token denied");
        check(!Tokens.match(token,null),"missing CSRF token denied");
        RateLimiter limiter=new RateLimiter(Clock.systemUTC(),2,3,2,60_000);
        check(limiter.allow("a") && limiter.allow("a") && !limiter.allow("a"),"per-client limit");
        check(limiter.allow("b") && !limiter.allow("c"),"global limit");
        System.out.println("TOTAL: "+checked+" checks passed");
    }
}
