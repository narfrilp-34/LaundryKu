package laundryku.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import laundryku.model.Pembayaran;
import laundryku.util.Koneksi;

public class PembayaranDao {

    public void simpan(Pembayaran p) throws SQLException {
        String sql = "INSERT INTO pembayaran "
                + "(id_transaksi, id_user, tgl_bayar, metode, jumlah_bayar) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getIdTransaksi());
            ps.setInt(2, p.getIdUser());
            ps.setDate(3, java.sql.Date.valueOf(p.getTglBayar()));
            ps.setString(4, p.getMetode());
            ps.setInt(5, p.getJumlahBayar());
            ps.executeUpdate();
        }
    }
}