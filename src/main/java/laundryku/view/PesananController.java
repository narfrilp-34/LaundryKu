package laundryku.view;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import laundryku.dao.TransaksiDao;
import laundryku.model.Pesanan;
import laundryku.util.FormatRupiah;

public class PesananController {
    @FXML private TextField txtCari;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TableView<Pesanan> tabel;
    @FXML private TableColumn<Pesanan, String> colKode, colPelanggan, colTgl,
            colTotal, colStatus, colBayar;
    @FXML private Label lblPesan;

    private final TransaksiDao dao = new TransaksiDao();
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private void initialize() {
        cmbStatus.getItems().addAll("Semua", "Proses", "Selesai");
        cmbStatus.setValue("Semua");

        colKode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKode()));
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));
        colTgl.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTglMasuk().format(TGL)));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(FormatRupiah.format(c.getValue().getTotal())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(huruf(c.getValue().getStatus())));
        colBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isLunas() ? "Lunas" : "Belum bayar"));

        // daftar diperbarui saat mengetik atau mengganti filter
        txtCari.textProperty().addListener((o, lama, baru) -> muat());
        cmbStatus.valueProperty().addListener((o, lama, baru) -> muat());
        muat();
    }

    private void muat() {
        try {
            String status = cmbStatus.getValue().toLowerCase();
            tabel.setItems(FXCollections.observableArrayList(
                    dao.cariPesanan(status, txtCari.getText())));
        } catch (SQLException e) {
            pesan("Gagal memuat data: " + e.getMessage(), false);
        }
    }

    @FXML
    private void tandaiSelesai() {
        Pesanan p = tabel.getSelectionModel().getSelectedItem();
        if (p == null) {
            pesan("Pilih pesanan di tabel dulu", false);
            return;
        }
        if ("selesai".equals(p.getStatus())) {
            pesan("Pesanan " + p.getKode() + " sudah selesai", false);
            return;
        }
        try {
            dao.tandaiSelesai(p.getId());
            pesan("Pesanan " + p.getKode() + " ditandai selesai", true);
            muat();
        } catch (SQLException e) {
            pesan("Gagal memperbarui: " + e.getMessage(), false);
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