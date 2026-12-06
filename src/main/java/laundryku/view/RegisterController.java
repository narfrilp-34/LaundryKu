package laundryku.view;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Stage;
import laundryku.dao.UserDao;

public class RegisterController {
    private static final String KODE_ADMIN = "admin123";

    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass, txtUlang, txtKode;
    @FXML private ComboBox<String> cmbRole;
    @FXML private Label lblPesan;

    private final UserDao userDao = new UserDao();

    @FXML
    private void initialize() {
        cmbRole.getItems().addAll("petugas", "admin");
        // kolom kode admin hanya muncul kalau memilih admin
        cmbRole.valueProperty().addListener((obs, lama, baru) -> {
            boolean admin = "admin".equals(baru);
            txtKode.setVisible(admin);
            txtKode.setManaged(admin);
        });
    }

    @FXML
    private void daftar() {
        lblPesan.setStyle("-fx-text-fill:#dc2626;");
        String user = txtUser.getText().trim();
        String pass = txtPass.getText();
        String role = cmbRole.getValue();

        if (user.isEmpty() || pass.isEmpty()) {
            lblPesan.setText("Username dan password wajib diisi");
            return;
        }
        if (pass.length() < 6) {
            lblPesan.setText("Password minimal 6 karakter");
            return;
        }
        if (!pass.equals(txtUlang.getText())) {
            lblPesan.setText("Password dan ulangi password tidak sama");
            return;
        }
        if (role == null) {
            lblPesan.setText("Pilih daftar sebagai admin atau petugas");
            return;
        }
        if (role.equals("admin") && !KODE_ADMIN.equals(txtKode.getText())) {
            lblPesan.setText("Kode admin salah");
            return;
        }

        try {
            userDao.daftar(user, pass, role);

            lblPesan.setStyle("-fx-text-fill:#16a34a;");
            lblPesan.setText("Akun berhasil dibuat (" + role + "). Silakan login.");
            txtPass.clear();
            txtUlang.clear();
            txtKode.clear();
        } catch (SQLIntegrityConstraintViolationException e) {
            lblPesan.setText("Username sudah dipakai");
        } catch (SQLException e) {
            lblPesan.setText(e.getMessage());
        }
    }

    @FXML
    private void keLogin() throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/laundryku/login.fxml"));
        Stage stage = (Stage) txtUser.getScene().getWindow();
        stage.getScene().setRoot(root);
    }
}