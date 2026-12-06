package laundryku.model;

public class User {
    private int id;
    private String username;
    private String role;

    public User(int id, String username, String role) {
        this.id = id;
        this.username = username;
        setRole(role);
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }

    public void setRole(String role) {
        if (!"admin".equals(role) && !"petugas".equals(role)) {
            throw new IllegalArgumentException("Peran harus admin atau petugas");
        }
        this.role = role;
    }

    public boolean isAdmin() { return "admin".equals(role); }
}
