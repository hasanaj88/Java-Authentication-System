package portfolio.fr01.security;
import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
public final class Tokens {
    private static final SecureRandom RANDOM = new SecureRandom();
    private Tokens() {}
    public static String create() {
        byte[] token = new byte[32]; RANDOM.nextBytes(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token);
    }
    public static boolean match(String expected, String supplied) {
        return expected != null && supplied != null && supplied.length() == expected.length() &&
            MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8));
    }
}
