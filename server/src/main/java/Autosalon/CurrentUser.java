package Autosalon;

public class CurrentUser {
    private static Authorization currentAuth;

    public static void setUser(Authorization auth) {
        currentAuth = auth;
    }

    public static Authorization getCurrentUser() {
        return currentAuth;
    }

    public static String getLogin() {
        return currentAuth != null ? currentAuth.getLogin() : null;
    }

    public static void clear() {
        currentAuth = null;
    }
}
