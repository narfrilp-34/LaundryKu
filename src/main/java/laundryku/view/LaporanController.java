package laundryku.view;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import laundryku.model.Pesanan;
import laundryku.service.LaporanService;
import laundryku.util.FormatRupiah;

public class LaporanController {
    @FXML private DatePicker dpDari, dpSampai;
    @FXML private TableView<Pesanan> tabel;
    @FXML private TableColumn<Pesanan, String> colKode, colPelanggan, colTgl,
            colTotal, colStatus, colBayar;
    @FXML private Label lblJumlah, lblStatus, lblTagihan, lblTerbayar, lblBelum, lblPesan;

    private final LaporanService service = new LaporanService();
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private void initialize() {
        colKode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKode()));
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));
        colTgl.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTglMasuk().format(TGL)));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(FormatRupiah.format(c.getValue().getTotal())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(huruf(c.getValue().getStatus())));
        colBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isLunas() ? "Lunas" : "Belum bayar"));

        // bawaan: dari tanggal 1 bulan ini sampai hari ini
        dpSampai.setValue(LocalDate.now());
        dpDari.setValue(LocalDate.now().withDayOfMonth(1));
        tampilkan();
    }

    @FXML
    private void tampilkan() {
        LocalDate dari = dpDari.getValue();
        LocalDate sampai = dpSampai.getValue();
        if (dari == null || sampai == null) {
            pesan("Isi tanggal awal dan tanggal akhir", false);
            return;
        }
        if (dari.isAfter(sampai)) {
            pesan("Tanggal awal tidak boleh setelah tanggal akhir", false);
            return;
        }
        try {
            List<Pesanan> data = service.ambil(dari, sampai);
            LaporanService.Ringkasan r = service.hitung(data);
            tabel.setItems(FXCollections.observableArrayList(data));

            lblJumlah.setText("Jumlah transaksi : " + r.jumlah);
            lblStatus.setText("Proses : " + r.perStatus.getOrDefault("proses", 0L)
                    + "   |   Selesai : " + r.perStatus.getOrDefault("selesai", 0L));
            lblTagihan.setText("Total tagihan : " + FormatRupiah.format(r.tagihan));
            lblTerbayar.setText("Sudah dibayar : " + FormatRupiah.format(r.terbayar));
            lblBelum.setText("Belum dibayar : " + FormatRupiah.format(r.getBelumBayar()));
            pesan(data.isEmpty() ? "Tidak ada transaksi pada periode ini" : "", data.isEmpty() ? false : true);
        } catch (SQLException e) {
            pesan("Gagal memuat laporan: " + e.getMessage(), false);
        }
    }

    private String huruf(String teks) {
        return teks.substring(0, 1).toUpperCase() + teks.substring(1);
    }

    private void pesan(String teks, boolean berhasil) {
        lblPesan.setStyle(berhasil ? "-fx-text-fill:#16a34a;" : "-fx-text-fill:#dc2626;");
        lblPesan.setText(teks);
    }
}
