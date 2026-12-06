package laundryku.view;

import java.sql.SQLException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import laundryku.dao.PembayaranDao;
import laundryku.dao.TransaksiDao;
import laundryku.exception.PembayaranKurangException;
import laundryku.model.Pembayaran;
import laundryku.model.Pesanan;
import laundryku.model.Transaksi;
import laundryku.util.FormatRupiah;
import laundryku.util.Sesi;

public class PembayaranController {
    @FXML private ComboBox<Pesanan> cmbPesanan;
    @FXML private ComboBox<String> cmbMetode;
    @FXML private TextField txtJumlah;
    @FXML private Label lblTotal, lblPesan;

    private final TransaksiDao transaksiDao = new TransaksiDao();
    private final PembayaranDao pembayaranDao = new PembayaranDao();

    @FXML
    private void initialize() {
        cmbMetode.getItems().addAll("Tunai", "Transfer", "QRIS");
        cmbPesanan.setConverter(new StringConverter<>() {
            @Override public String toString(Pesanan p) {
                return p == null ? "" : p.getKode() + " - " + p.getNamaPelanggan()
                        + " (" + FormatRupiah.format(p.getTotal()) + ")";
            }
            @Override public Pesanan fromString(String s) { return null; }
        });

        cmbPesanan.valueProperty().addListener((o, lama, baru) -> {
            lblTotal.setText(baru == null ? ""
                    : "Total tagihan : " + FormatRupiah.format(baru.getTotal()));
            aturJumlah();
        });
        cmbMetode.valueProperty().addListener((o, lama, baru) -> aturJumlah());
        muat();
    }

    private void muat() {
        try {
            // stream: hanya pesanan yang belum lunas
            List<Pesanan> belum = transaksiDao.cariPesanan("semua", "").stream()
                    .filter(p -> !p.isLunas())
                    .toList();
            cmbPesanan.setItems(FXCollections.observableArrayList(belum));
        } catch (SQLException e) {
            pesan("Gagal memuat data: " + e.getMessage(), false);
        }
    }

    // transfer dan QRIS dibayar pas, hanya tunai yang boleh diisi bebas
    private void aturJumlah() {
        Pesanan p = cmbPesanan.getValue();
        String metode = cmbMetode.getValue();
        boolean pas = metode != null && !metode.equals("Tunai");
        txtJumlah.setDisable(pas);
        if (pas && p != null) {
            txtJumlah.setText(String.valueOf(p.getTotal()));
        }
    }

    @FXML
    private void bayar() {
        Pesanan pilihan = cmbPesanan.getValue();
        if (pilihan == null) {
            pesan("Pilih pesanan dulu", false);
            return;
        }
        if (cmbMetode.getValue() == null) {
            pesan("Pilih metode pembayaran", false);
            return;
        }
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            Transaksi t = transaksiDao.cariById(pilihan.getId());
            t.validasiPembayaran(jumlah);                    // AB-03 dilempar di sini
            pembayaranDao.simpan(new Pembayaran(t.getId(), Sesi.getUser().getId(),
                    cmbMetode.getValue().toLowerCase(), jumlah));

            int kembalian = jumlah - t.getTotal();
            cmbPesanan.setValue(null);
            cmbMetode.setValue(null);
            txtJumlah.clear();
            lblTotal.setText("");
            muat();
            pesan(kembalian > 0
                    ? "Pembayaran berhasil. Kembalian " + FormatRupiah.format(kembalian)
                    : "Pembayaran berhasil", true);
        } catch (NumberFormatException e) {
            pesan("Jumlah bayar harus berupa angka", false);
        } catch (PembayaranKurangException e) {
            pesan(e.getMessage(), false);                    // ditangkap di sini
        } catch (SQLException e) {
            pesan("Gagal menyimpan pembayaran: " + e.getMessage(), false);
        }
    }

    private void pesan(String teks, boolean berhasil) {
        lblPesan.setStyle(berhasil ? "-fx-text-fill:#16a34a;" : "-fx-text-fill:#dc2626;");
        lblPesan.setText(teks);
    }
}