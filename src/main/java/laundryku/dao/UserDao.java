package laundryku.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import laundryku.model.User;
import laundryku.util.Koneksi;

public class UserDao {

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT id_user, username, role FROM users "
                   + "WHERE username=? AND password=SHA2(?,256)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id_user"),
                            rs.getString("username"), rs.getString("role"));
                }
            }
        }
        return null;
    }

    public void daftar(String username, String password, String role)
            throws SQLException {
        String sql = "INSERT INTO users (username, password, role) "
                   + "VALUES (?, SHA2(?,256), ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ps.executeUpdate();
        }
    }

    public List<User> cariSemua() throws SQLException {
        List<User> hasil = new ArrayList<>();
        String sql = "SELECT id_user, username, role FROM users ORDER BY username";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new User(rs.getInt("id_user"),
                        rs.getString("username"), rs.getString("role")));
            }
        }
        return hasil;
    }

    public void ubahRole(int id, String role) throws SQLException {
        String sql = "UPDATE users SET role=? WHERE id_user=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, role);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id_user=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
