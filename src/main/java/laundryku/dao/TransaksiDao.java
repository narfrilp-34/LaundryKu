package laundryku.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import laundryku.model.Pesanan;
import laundryku.util.Koneksi;
import laundryku.exception.BeratTidakValidException;
import laundryku.model.DetailTransaksi;
import laundryku.model.Layanan;
import laundryku.model.Pelanggan;
import laundryku.model.Transaksi;
import java.time.LocalDate;

public class TransaksiDao {

    // status: "semua", "proses", atau "selesai"
    public List<Pesanan> cariPesanan(String status, String kata) throws SQLException {
        List<Pesanan> hasil = new ArrayList<>();
        String sql = "SELECT t.id_transaksi, t.kode_transaksi, p.nama_pelanggan, "
                + "t.tgl_masuk, t.total, t.status, "
                + "COALESCE(SUM(b.jumlah_bayar), 0) AS dibayar "
                + "FROM transaksi t "
                + "JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan "
                + "LEFT JOIN pembayaran b ON b.id_transaksi = t.id_transaksi "
                + "WHERE (? = 'semua' OR t.status = ?) "
                + "AND (t.kode_transaksi LIKE ? OR p.nama_pelanggan LIKE ?) "
                + "GROUP BY t.id_transaksi, p.nama_pelanggan "
                + "ORDER BY t.id_transaksi DESC";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, status);
            ps.setString(3, "%" + kata + "%");
            ps.setString(4, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pesanan(
                            rs.getInt("id_transaksi"),
                            rs.getString("kode_transaksi"),
                            rs.getString("nama_pelanggan"),
                            rs.getDate("tgl_masuk").toLocalDate(),
                            rs.getInt("total"),
                            rs.getString("status"),
                            rs.getInt("dibayar")));
                }
            }
        }
        return hasil;
    }

    public void tandaiSelesai(int idTransaksi) throws SQLException {
        String sql = "UPDATE transaksi SET status='selesai', tgl_selesai=CURDATE() "
                + "WHERE id_transaksi=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            ps.executeUpdate();
        }
    }
    public Transaksi cariById(int id) throws SQLException {
        String sqlMaster = "SELECT kode_transaksi, id_user, id_pelanggan "
                + "FROM transaksi WHERE id_transaksi=?";
        String sqlDetail = "SELECT id_layanan, berat, harga_satuan "
                + "FROM detail_transaksi WHERE id_transaksi=?";
        Transaksi t;
        try (Connection c = Koneksi.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(sqlMaster)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;
                    Pelanggan p = new PelangganDao().cariById(rs.getInt("id_pelanggan"));
                    t = new Transaksi(rs.getString("kode_transaksi"),
                            rs.getInt("id_user"), p);
                    t.setId(id);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    LayananDao layananDao = new LayananDao();
                    while (rs.next()) {
                        Layanan asli = layananDao.cariById(rs.getInt("id_layanan"));
                        // pakai harga saat transaksi dibuat, bukan harga terbaru
                        Layanan saatItu = new Layanan(asli.getId(), asli.getNama(),
                                rs.getInt("harga_satuan"));
                        try {
                            t.tambahDetail(new DetailTransaksi(saatItu, rs.getDouble("berat")));
                        } catch (BeratTidakValidException e) {
                            throw new SQLException("Data detail tidak valid", e);
                        }
                    }
                }
            }
        }
        return t;
    } 
    public List<Pesanan> cariPeriode(LocalDate dari, LocalDate sampai) throws SQLException {
        List<Pesanan> hasil = new ArrayList<>();
        String sql = "SELECT t.id_transaksi, t.kode_transaksi, p.nama_pelanggan, "
                + "t.tgl_masuk, t.total, t.status, "
                + "COALESCE(SUM(b.jumlah_bayar), 0) AS dibayar "
                + "FROM transaksi t "
                + "JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan "
                + "LEFT JOIN pembayaran b ON b.id_transaksi = t.id_transaksi "
                + "WHERE t.tgl_masuk BETWEEN ? AND ? "
                + "GROUP BY t.id_transaksi, p.nama_pelanggan "
                + "ORDER BY t.tgl_masuk, t.id_transaksi";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(dari));
            ps.setDate(2, java.sql.Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pesanan(
                            rs.getInt("id_transaksi"),
                            rs.getString("kode_transaksi"),
                            rs.getString("nama_pelanggan"),
                            rs.getDate("tgl_masuk").toLocalDate(),
                            rs.getInt("total"),
                            rs.getString("status"),
                            rs.getInt("dibayar")));
                }
            }
        }
        return hasil;
    }
}