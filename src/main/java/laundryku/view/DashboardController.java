package laundryku.view;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import laundryku.model.Pesanan;
import laundryku.service.LaporanService;
import laundryku.util.FormatRupiah;
import laundryku.util.Koneksi;
import laundryku.util.Sesi;

public class DashboardController {
    @FXML private Label lblSelamat, lblJumlah, lblProses, lblSelesai, lblPendapatan, lblPesan;
    @FXML private TableView<Baris> tabel;

    private final LaporanService service = new LaporanService();

    // Satu baris pada tabel "Transaksi terbaru"
    public static class Baris {
        String kode, pelanggan, tanggal, total, status;
    }

    @FXML
    private void initialize() {
        lblSelamat.setText("Selamat datang, " + Sesi.getUser().getUsername());
        try {
            LocalDate hariIni = LocalDate.now();
            List<Pesanan> data = service.ambil(hariIni.withDayOfMonth(1), hariIni);
            LaporanService.Ringkasan r = service.hitung(data);

            lblJumlah.setText(String.valueOf(r.jumlah));
            lblProses.setText(String.valueOf(r.perStatus.getOrDefault("proses", 0L)));
            lblSelesai.setText(String.valueOf(r.perStatus.getOrDefault("selesai", 0L)));
            lblPendapatan.setText(FormatRupiah.format(r.terbayar));
        } catch (SQLException e) {
            lblPesan.setText("Gagal memuat ringkasan: " + e.getMessage());
        }

        siapkanTabel();
        try {
            isiTabel();
        } catch (SQLException e) {
            lblPesan.setText("Gagal memuat transaksi terbaru: " + e.getMessage());
        }
    }

    private void siapkanTabel() {
        tabel.getColumns().add(kolom("Kode", 150, b -> b.kode));
        tabel.getColumns().add(kolom("Pelanggan", 180, b -> b.pelanggan));
        tabel.getColumns().add(kolom("Tanggal", 110, b -> b.tanggal));
        tabel.getColumns().add(kolom("Total", 120, b -> b.total));
        tabel.getColumns().add(kolom("Status", 90, b -> b.status));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tabel.setPlaceholder(new Label("Belum ada transaksi"));
    }

    private TableColumn<Baris, String> kolom(String judul, double lebar,
                                             java.util.function.Function<Baris, String> isi) {
        TableColumn<Baris, String> k = new TableColumn<>(judul);
        k.setPrefWidth(lebar);
        k.setCellValueFactory(c -> new SimpleStringProperty(isi.apply(c.getValue())));
        return k;
    }

    private void isiTabel() throws SQLException {
        String sql = "SELECT t.kode_transaksi, p.nama_pelanggan, t.tgl_masuk, t.total, t.status "
                   + "FROM transaksi t JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan "
                   + "ORDER BY t.id_transaksi DESC LIMIT 5";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Baris b = new Baris();
                b.kode = rs.getString("kode_transaksi");
                b.pelanggan = rs.getString("nama_pelanggan");
                b.tanggal = rs.getDate("tgl_masuk").toString();
                b.total = "Rp" + String.format("%,d", rs.getLong("total")).replace(',', '.');
                String st = rs.getString("status");
                b.status = st.substring(0, 1).toUpperCase() + st.substring(1);
                tabel.getItems().add(b);
            }
        }
    }
}
