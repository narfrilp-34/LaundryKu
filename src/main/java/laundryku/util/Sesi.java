package laundryku.util;

import laundryku.model.User;

public class Sesi {
    private static User user;

    public static void setUser(User u) { user = u; }
    public static User getUser() { return user; }
    public static void keluar() { user = null; }
}