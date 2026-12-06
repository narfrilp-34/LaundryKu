package laundryku.view;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import laundryku.dao.PelangganDao;
import laundryku.model.Pelanggan;
import laundryku.model.PelangganMember;
import laundryku.model.PelangganUmum;
import laundryku.model.PelangganVip;

public class PelangganController {
    @FXML private TextField txtCari, txtNama, txtHp, txtAlamat;
    @FXML private ComboBox<String> cmbJenis;
    @FXML private TableView<Pelanggan> tabel;
    @FXML private TableColumn<Pelanggan, String> colNama, colHp, colAlamat, colJenis;
    @FXML private Label lblPesan;

    private final PelangganDao dao = new PelangganDao();
    private Pelanggan terpilih;

    @FXML
    private void initialize() {
        cmbJenis.getItems().addAll("Umum", "Member", "VIP");
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));
        colHp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNoHp()));
        colAlamat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlamat()));
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(label(c.getValue().getJenis())));
        tabel.getSelectionModel().selectedItemProperty().addListener((o, lama, baru) -> {
            terpilih = baru;
            if (baru != null) {
                txtNama.setText(baru.getNama());
                txtHp.setText(baru.getNoHp());
                txtAlamat.setText(baru.getAlamat());
                cmbJenis.setValue(label(baru.getJenis()));
            }
        });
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

    // membuat objek subclass Pelanggan sesuai jenis yang dipilih
    private Pelanggan susun(int id) {
        String hp = txtHp.getText().trim();
        String jenis = cmbJenis.getValue();
        if (hp.isEmpty() || !hp.matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus 8 sampai 15 angka");
        }
        if (jenis == null) {
            throw new IllegalArgumentException("Pilih jenis pelanggan");
        }
        String nama = txtNama.getText();
        String alamat = txtAlamat.getText().trim();
        switch (jenis.toLowerCase()) {
            case "member": return new PelangganMember(id, nama, hp, alamat);
            case "vip":    return new PelangganVip(id, nama, hp, alamat);
            default:       return new PelangganUmum(id, nama, hp, alamat);
        }
    }

    @FXML
    private void simpan() {
        try {
            dao.simpan(susun(0));
            pesan("Pelanggan berhasil disimpan", true);
            bersih();
            muat(txtCari.getText());
        } catch (IllegalArgumentException e) {
            pesan(e.getMessage(), false);
        } catch (SQLIntegrityConstraintViolationException e) {
            pesan("No HP sudah dipakai pelanggan lain", false);
        } catch (SQLException e) {
            pesan("Gagal menyimpan: " + e.getMessage(), false);
        }
    }

    @FXML
    private void ubah() {
        if (terpilih == null) {
            pesan("Pilih pelanggan di tabel dulu", false);
            return;
        }
        try {
            dao.ubah(susun(terpilih.getId()));
            pesan("Pelanggan berhasil diubah", true);
            bersih();
            muat(txtCari.getText());
        } catch (IllegalArgumentException e) {
            pesan(e.getMessage(), false);
        } catch (SQLIntegrityConstraintViolationException e) {
            pesan("No HP sudah dipakai pelanggan lain", false);
        } catch (SQLException e) {
            pesan("Gagal mengubah: " + e.getMessage(), false);
        }
    }

    @FXML
    private void hapus() {
        if (terpilih == null) {
            pesan("Pilih pelanggan di tabel dulu", false);
            return;
        }
        try {
            dao.hapus(terpilih.getId());
            pesan("Pelanggan berhasil dihapus", true);
            bersih();
            muat(txtCari.getText());
        } catch (SQLIntegrityConstraintViolationException e) {
            pesan("Pelanggan sudah punya transaksi, tidak bisa dihapus", false);
        } catch (SQLException e) {
            pesan("Gagal menghapus: " + e.getMessage(), false);
        }
    }

    @FXML
    private void bersih() {
        txtNama.clear();
        txtHp.clear();
        txtAlamat.clear();
        cmbJenis.setValue(null);
        terpilih = null;
        tabel.getSelectionModel().clearSelection();
    }

    private String label(String jenis) {
    if ("vip".equals(jenis)) return "VIP";
    return jenis.substring(0, 1).toUpperCase() + jenis.substring(1);
    }
    
    private void pesan(String teks, boolean berhasil) {
        lblPesan.setStyle(berhasil ? "-fx-text-fill:#16a34a;" : "-fx-text-fill:#dc2626;");
        lblPesan.setText(teks);
    }
}