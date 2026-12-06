package laundryku.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import laundryku.model.Pelanggan;
import laundryku.model.PelangganMember;
import laundryku.model.PelangganUmum;
import laundryku.model.PelangganVip;
import laundryku.util.Koneksi;

public class PelangganDao implements Dao<Pelanggan, Integer> {

    private Pelanggan buat(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_pelanggan");
        String nama = rs.getString("nama_pelanggan");
        String hp = rs.getString("no_hp");
        String alamat = rs.getString("alamat");
        switch (rs.getString("jenis")) {
            case "member": return new PelangganMember(id, nama, hp, alamat);
            case "vip":    return new PelangganVip(id, nama, hp, alamat);
            default:       return new PelangganUmum(id, nama, hp, alamat);
        }
    }

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_hp, alamat, jenis) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getJenis());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama_pelanggan=?, no_hp=?, alamat=?, "
                   + "jenis=? WHERE id_pelanggan=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getJenis());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Integer id) throws SQLException {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cariNama("");
    }

    public List<Pelanggan> cariNama(String kata) throws SQLException {
        List<Pelanggan> hasil = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan WHERE nama_pelanggan LIKE ? "
                   + "OR no_hp LIKE ? ORDER BY nama_pelanggan";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(buat(rs));
            }
        }
        return hasil;
    }

    @Override
    public Pelanggan cariById(Integer id) throws SQLException {
        String sql = "SELECT * FROM pelanggan WHERE id_pelanggan=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return buat(rs);
            }
        }
        return null;
    }
}