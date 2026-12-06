package laundryku.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import laundryku.model.DetailTransaksi;
import laundryku.model.Transaksi;
import laundryku.util.Koneksi;

public class TransaksiService {

    public void simpanTransaksi(Transaksi t) throws SQLException {
        String sqlMaster = "INSERT INTO transaksi "
                + "(kode_transaksi, id_user, id_pelanggan, tgl_masuk, total, diskon) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_transaksi "
                + "(id_transaksi, id_layanan, berat, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";

        Connection c = null;
        try {
            c = Koneksi.getConnection();
            c.setAutoCommit(false);            // mulai transaksi database

            int idBaru;
            try (PreparedStatement ps = c.prepareStatement(sqlMaster,
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, t.getKode());
                ps.setInt(2, t.getIdUser());
                ps.setInt(3, t.getPelanggan().getId());
                ps.setDate(4, java.sql.Date.valueOf(t.getTglMasuk()));
                ps.setInt(5, t.getTotal());
                ps.setInt(6, t.getDiskon());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    idBaru = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
                for (DetailTransaksi d : t.getDetail()) {
                    ps.setInt(1, idBaru);
                    ps.setInt(2, d.getLayanan().getId());
                    ps.setDouble(3, d.getBerat());
                    ps.setInt(4, d.getHargaSatuan());
                    ps.setInt(5, d.getSubtotal());
                    ps.executeUpdate();
                }
            }

            c.commit();                        // semua berhasil: simpan permanen
            t.setId(idBaru);
        } catch (SQLException e) {
            if (c != null) c.rollback();       // ada yang gagal: batalkan semuanya
            throw e;
        } finally {
            if (c != null) {
                c.setAutoCommit(true);
                c.close();
            }
        }
    }
}
