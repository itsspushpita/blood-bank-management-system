package bloodbank.util;

/**
 * Stores the username of the logged-in administrator.
 */
public class Session {

    private static String username;

    public static void login(String name) {
        username = name;
    }

    public static void logout() {
        username = null;
    }

    public static String getUsername() {
        return username;
    }
}
