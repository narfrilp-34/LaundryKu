package laundryku.view;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import laundryku.dao.LayananDao;
import laundryku.dao.PelangganDao;
import laundryku.exception.BeratTidakValidException;
import laundryku.model.DetailTransaksi;
import laundryku.model.Layanan;
import laundryku.model.Pelanggan;
import laundryku.model.Transaksi;
import laundryku.service.TransaksiService;
import laundryku.util.FormatRupiah;
import laundryku.util.Sesi;

public class TransaksiController {
    @FXML private TextField txtCariPelanggan;
    @FXML private ComboBox<Pelanggan> cmbPelanggan;
    @FXML private ComboBox<Layanan> cmbLayanan;
    @FXML private TextField txtBerat;
    @FXML private TableView<DetailTransaksi> tabelItem;
    @FXML private TableColumn<DetailTransaksi, String> colLayanan, colBerat, colHarga, colSubtotal;
    @FXML private Label lblSubtotal, lblDiskon, lblTotal, lblPesan;

    private final ObservableList<DetailTransaksi> items = FXCollections.observableArrayList();
    private final TransaksiService service = new TransaksiService();

    @FXML
    private void initialize() {
        try {
            FilteredList<Pelanggan> daftar = new FilteredList<>(
                    FXCollections.observableArrayList(new PelangganDao().cariSemua()), p -> true);
            cmbPelanggan.setItems(daftar);
            txtCariPelanggan.textProperty().addListener((o, lama, baru) -> {
                String kata = baru.toLowerCase();
                daftar.setPredicate(p -> p.getNama().toLowerCase().contains(kata)
                        || p.getNoHp().contains(kata));
                cmbPelanggan.show();
            });
            cmbLayanan.setItems(FXCollections.observableArrayList(new LayananDao().cariSemua()));
        } catch (SQLException e) {
            pesan("Gagal memuat data: " + e.getMessage(), false);
        }

        cmbPelanggan.setConverter(new StringConverter<>() {
            @Override public String toString(Pelanggan p) {
                return p == null ? "" : p.getNama() + " (" + labelJenis(p.getJenis()) + ")";
            }
            @Override public Pelanggan fromString(String s) { return null; }
        });
        cmbLayanan.setConverter(new StringConverter<>() {
            @Override public String toString(Layanan l) { return l == null ? "" : l.getNama(); }
            @Override public Layanan fromString(String s) { return null; }
        });

        colLayanan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLayanan().getNama()));
        colBerat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBerat() + " kg"));
        colHarga.setCellValueFactory(c -> new SimpleStringProperty(FormatRupiah.format(c.getValue().getHargaSatuan())));
        colSubtotal.setCellValueFactory(c -> new SimpleStringProperty(FormatRupiah.format(c.getValue().getSubtotal())));
        tabelItem.setItems(items);

        // diskon dihitung ulang saat pelanggan diganti
        cmbPelanggan.valueProperty().addListener((o, lama, baru) -> ringkas());
        ringkas();
    }

    @FXML
    private void tambah() {
        Layanan layanan = cmbLayanan.getValue();
        if (layanan == null) {
            pesan("Pilih layanan dulu", false);
            return;
        }
        try {
            double berat = Double.parseDouble(txtBerat.getText().trim().replace(',', '.'));
            items.add(new DetailTransaksi(layanan, berat));   // AB-01 diperiksa di sini
            txtBerat.clear();
            cmbLayanan.setValue(null);
            lblPesan.setText("");
            ringkas();
        } catch (NumberFormatException e) {
            pesan("Berat harus berupa angka", false);
        } catch (BeratTidakValidException e) {
            pesan(e.getMessage(), false);
        }
    }

    @FXML
    private void hapusItem() {
        DetailTransaksi d = tabelItem.getSelectionModel().getSelectedItem();
        if (d == null) {
            pesan("Pilih item di tabel dulu", false);
            return;
        }
        items.remove(d);
        ringkas();
    }

    @FXML
    private void simpan() {
        Pelanggan pelanggan = cmbPelanggan.getValue();
        if (pelanggan == null) {
            pesan("Pilih pelanggan dulu", false);
            return;
        }
        if (items.isEmpty()) {
            pesan("Tambahkan minimal satu item", false);
            return;
        }
        String kode = "LDR" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
        Transaksi t = new Transaksi(kode, Sesi.getUser().getId(), pelanggan);
        items.forEach(t::tambahDetail);

        try {
            service.simpanTransaksi(t);
            Alert struk = new Alert(Alert.AlertType.INFORMATION);
            struk.setTitle("Transaksi tersimpan");
            struk.setHeaderText("Struk");
            struk.setContentText(t.cetakStruk());
            struk.showAndWait();
            batal();
            pesan("Transaksi " + kode + " berhasil disimpan", true);
        } catch (SQLException e) {
            pesan("Transaksi dibatalkan, tidak ada data tersimpan: " + e.getMessage(), false);
        }
    }

    @FXML
    private void batal() {
        items.clear();
        txtCariPelanggan.clear();
        cmbPelanggan.setValue(null);
        cmbLayanan.setValue(null);
        txtBerat.clear();
        ringkas();
    }

    private void ringkas() {
        int subtotal = items.stream().mapToInt(DetailTransaksi::getSubtotal).sum();
        Pelanggan p = cmbPelanggan.getValue();
        int diskon = (p == null) ? 0 : p.hitungDiskon(subtotal);   // AB-02, polimorfisme
        lblSubtotal.setText("Subtotal : " + FormatRupiah.format(subtotal));
        lblDiskon.setText("Diskon   : " + FormatRupiah.format(diskon));
        lblTotal.setText("Total    : " + FormatRupiah.format(subtotal - diskon));
    }

    private String labelJenis(String jenis) {
        if ("vip".equals(jenis)) return "VIP";
        return jenis.substring(0, 1).toUpperCase() + jenis.substring(1);
    }

    private void pesan(String teks, boolean berhasil) {
        lblPesan.setStyle(berhasil ? "-fx-text-fill:#16a34a;" : "-fx-text-fill:#dc2626;");
        lblPesan.setText(teks);
    }
}