package laundryku.view;

import java.util.List;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import laundryku.model.User;
import laundryku.util.Sesi;

public class MainController {
    @FXML private BorderPane root;
    @FXML private Label lblUser;
    @FXML private Button btnDashboard, btnTransaksi, btnPesanan, btnPembayaran, btnLayanan, btnPelanggan, btnUser, btnLaporan;

    @FXML
    private void initialize() {
        User u = Sesi.getUser();
        lblUser.setText(u.getUsername() + " (" + u.getRole() + ")");
        btnLayanan.setVisible(u.isAdmin());   // hak akses: hanya admin
        btnLayanan.setManaged(u.isAdmin());
        btnUser.setVisible(u.isAdmin());
        btnUser.setManaged(u.isAdmin());
        btnLaporan.setVisible(u.isAdmin());
        btnLaporan.setManaged(u.isAdmin());
        bukaDashboard();
    }

    private void buka(String fxml, Button tombol) {
        for (Button b : List.of(btnDashboard, btnTransaksi, btnPesanan, btnPembayaran, btnLayanan, btnPelanggan, btnUser, btnLaporan)) {
            b.getStyleClass().remove("menu-aktif");
        }
        tombol.getStyleClass().add("menu-aktif");

        try {
            Parent halaman = FXMLLoader.load(getClass().getResource("/laundryku/" + fxml));
            root.setCenter(halaman);
        } catch (Exception e) {
            root.setCenter(new Label("Halaman " + fxml + " belum dibuat"));
        }
    }

    @FXML private void bukaDashboard() { buka("dashboard.fxml", btnDashboard); }
    @FXML private void bukaTransaksi() { buka("transaksi.fxml", btnTransaksi); }
    @FXML private void bukaPesanan() { buka("pesanan.fxml", btnPesanan); }
    @FXML private void bukaPembayaran() { buka("pembayaran.fxml", btnPembayaran); }
    @FXML private void bukaLayanan()   { buka("layanan.fxml", btnLayanan); }
    @FXML private void bukaPelanggan() { buka("pelanggan.fxml", btnPelanggan); }
    @FXML private void bukaUser() { buka("user.fxml", btnUser); }
    @FXML private void bukaLaporan() { buka("laporan.fxml", btnLaporan); }

    @FXML
    private void keluar() throws Exception {
        Sesi.keluar();
        Parent login = FXMLLoader.load(getClass().getResource("/laundryku/login.fxml"));
        root.getScene().setRoot(login);
    }
}