package laundryku.view;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import laundryku.dao.LayananDao;
import laundryku.model.Layanan;
import laundryku.util.FormatRupiah;

public class LayananController {
    @FXML private TextField txtCari, txtNama, txtHarga;
    @FXML private TableView<Layanan> tabel;
    @FXML private TableColumn<Layanan, String> colNama, colHarga;
    @FXML private Label lblPesan;

    private final LayananDao dao = new LayananDao();
    private Layanan terpilih;

    @FXML
    private void initialize() {
        colNama.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getNama()));
        colHarga.setCellValueFactory(c ->
                new SimpleStringProperty(FormatRupiah.format(c.getValue().getHargaPerKg())));

        // klik baris tabel: isi form dengan data baris itu
        tabel.getSelectionModel().selectedItemProperty().addListener((o, lama, baru) -> {
            terpilih = baru;
            if (baru != null) {
                txtNama.setText(baru.getNama());
                txtHarga.setText(String.valueOf(baru.getHargaPerKg()));
            }
        });
        // pencarian langsung saat mengetik
        txtCari.textProperty().addListener((o, lama, baru) -> muat(baru));
        muat("");
    }

    private void muat(String kata) {
        try {
            tabel.setItems(FXCollections.observableArrayList(dao.cariNama(kata)));
        } catch (SQLException e) {
            pesan("Gagal memuat data: " + e.getMessage(), false);
        }
    }

    @FXML
    private void simpan() {
        try {
            int harga = Integer.parseInt(txtHarga.getText().trim());
            dao.simpan(new Layanan(0, txtNama.getText(), harga));
            pesan("Layanan berhasil disimpan", true);
            bersih();
            muat(txtCari.getText());
        } catch (NumberFormatException e) {
            pesan("Harga harus berupa angka", false);
        } catch (IllegalArgumentException e) {
            pesan(e.getMessage(), false);
        } catch (SQLException e) {
            pesan("Gagal menyimpan: " + e.getMessage(), false);
        }
    }

    @FXML
    private void ubah() {
        if (terpilih == null) {
            pesan("Pilih layanan di tabel dulu", false);
            return;
        }
        try {
            int harga = Integer.parseInt(txtHarga.getText().trim());
            dao.ubah(new Layanan(terpilih.getId(), txtNama.getText(), harga));
            pesan("Layanan berhasil diubah", true);
            bersih();
            muat(txtCari.getText());
        } catch (NumberFormatException e) {
            pesan("Harga harus berupa angka", false);
        } catch (IllegalArgumentException e) {
            pesan(e.getMessage(), false);
        } catch (SQLException e) {
            pesan("Gagal mengubah: " + e.getMessage(), false);
        }
    }

    @FXML
    private void hapus() {
        if (terpilih == null) {
            pesan("Pilih layanan di tabel dulu", false);
            return;
        }
        try {
            dao.hapus(terpilih.getId());
            pesan("Layanan berhasil dihapus", true);
            bersih();
            muat(txtCari.getText());
        } catch (SQLIntegrityConstraintViolationException e) {
            pesan("Layanan sudah dipakai di transaksi, tidak bisa dihapus", false);
        } catch (SQLException e) {
            pesan("Gagal menghapus: " + e.getMessage(), false);
        }
    }

    @FXML
    private void bersih() {
        txtNama.clear();
        txtHarga.clear();
        terpilih = null;
        tabel.getSelectionModel().clearSelection();
    }

    private void pesan(String teks, boolean berhasil) {
        lblPesan.setStyle(berhasil ? "-fx-text-fill:#16a34a;" : "-fx-text-fill:#dc2626;");
        lblPesan.setText(teks);
    }
}
