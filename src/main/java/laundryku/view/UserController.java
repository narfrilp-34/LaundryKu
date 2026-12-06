package laundryku.view;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import laundryku.dao.UserDao;
import laundryku.model.User;
import laundryku.util.Sesi;

public class UserController {
    @FXML private TableView<User> tabel;
    @FXML private TableColumn<User, String> colUsername, colRole;
    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private ComboBox<String> cmbRole;
    @FXML private Label lblPesan;

    private final UserDao dao = new UserDao();
    private User terpilih;

    @FXML
    private void initialize() {
        cmbRole.getItems().addAll("Admin", "Petugas");
        colUsername.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(huruf(c.getValue().getRole())));

        tabel.getSelectionModel().selectedItemProperty().addListener((o, lama, baru) -> {
            terpilih = baru;
            if (baru != null) {
                txtUser.setText(baru.getUsername());
                cmbRole.setValue(huruf(baru.getRole()));
            }
        });
        muat();
    }

    private void muat() {
        try {
            tabel.setItems(FXCollections.observableArrayList(dao.cariSemua()));
        } catch (SQLException e) {
            pesan("Gagal memuat data: " + e.getMessage(), false);
        }
    }

    @FXML
    private void tambah() {
        String user = txtUser.getText().trim();
        String pass = txtPass.getText();
        String peran = cmbRole.getValue();
        if (user.isEmpty() || pass.isEmpty()) {
            pesan("Username dan password wajib diisi", false);
            return;
        }
        if (pass.length() < 6) {
            pesan("Password minimal 6 karakter", false);
            return;
        }
        if (peran == null) {
            pesan("Pilih peran akun", false);
            return;
        }
        try {
            dao.daftar(user, pass, peran.toLowerCase());
            pesan("Akun " + user + " berhasil dibuat", true);
            bersih();
            muat();
        } catch (SQLIntegrityConstraintViolationException e) {
            pesan("Username sudah dipakai", false);
        } catch (SQLException e) {
            pesan("Gagal menyimpan: " + e.getMessage(), false);
        }
    }

    @FXML
    private void ubahPeran() {
        if (terpilih == null) {
            pesan("Pilih akun di tabel dulu", false);
            return;
        }
        if (terpilih.getId() == Sesi.getUser().getId()) {
            pesan("Peran akun yang sedang dipakai tidak bisa diubah", false);
            return;
        }
        if (cmbRole.getValue() == null) {
            pesan("Pilih peran baru", false);
            return;
        }
        try {
            dao.ubahRole(terpilih.getId(), cmbRole.getValue().toLowerCase());
            pesan("Peran " + terpilih.getUsername() + " berhasil diubah", true);
            bersih();
            muat();
        } catch (SQLException e) {
            pesan("Gagal mengubah: " + e.getMessage(), false);
        }
    }

    @FXML
    private void hapus() {
        if (terpilih == null) {
            pesan("Pilih akun di tabel dulu", false);
            return;
        }
        if (terpilih.getId() == Sesi.getUser().getId()) {
            pesan("Akun yang sedang dipakai tidak bisa dihapus", false);
            return;
        }
        try {
            dao.hapus(terpilih.getId());
            pesan("Akun " + terpilih.getUsername() + " berhasil dihapus", true);
            bersih();
            muat();
        } catch (SQLIntegrityConstraintViolationException e) {
            pesan("Akun sudah punya transaksi, tidak bisa dihapus", false);
        } catch (SQLException e) {
            pesan("Gagal menghapus: " + e.getMessage(), false);
        }
    }

    @FXML
    private void bersih() {
        txtUser.clear();
        txtPass.clear();
        cmbRole.setValue(null);
        terpilih = null;
        tabel.getSelectionModel().clearSelection();
    }

    private String huruf(String teks) {
        return teks.substring(0, 1).toUpperCase() + teks.substring(1);
    }

    private void pesan(String teks, boolean berhasil) {
        lblPesan.setStyle(berhasil ? "-fx-text-fill:#16a34a;" : "-fx-text-fill:#dc2626;");
        lblPesan.setText(teks);
    }
}