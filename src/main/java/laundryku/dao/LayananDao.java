package laundryku.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import laundryku.model.Layanan;
import laundryku.util.Koneksi;

public class LayananDao implements Dao<Layanan, Integer> {

    @Override
    public void simpan(Layanan l) throws SQLException {
        String sql = "INSERT INTO layanan (nama_layanan, harga_per_kg) VALUES (?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, l.getNama());
            ps.setInt(2, l.getHargaPerKg());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Layanan l) throws SQLException {
        String sql = "UPDATE layanan SET nama_layanan=?, harga_per_kg=? WHERE id_layanan=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, l.getNama());
            ps.setInt(2, l.getHargaPerKg());
            ps.setInt(3, l.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Integer id) throws SQLException {
        String sql = "DELETE FROM layanan WHERE id_layanan=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Layanan> cariSemua() throws SQLException {
        return cariNama("");
    }

    public List<Layanan> cariNama(String kata) throws SQLException {
        List<Layanan> hasil = new ArrayList<>();
        String sql = "SELECT * FROM layanan WHERE nama_layanan LIKE ? ORDER BY nama_layanan";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Layanan(rs.getInt("id_layanan"),
                            rs.getString("nama_layanan"), rs.getInt("harga_per_kg")));
                }
            }
        }
        return hasil;
    }

    @Override
    public Layanan cariById(Integer id) throws SQLException {
        String sql = "SELECT * FROM layanan WHERE id_layanan=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Layanan(rs.getInt("id_layanan"),
                            rs.getString("nama_layanan"), rs.getInt("harga_per_kg"));
                }
            }
        }
        return null;
    }
}
