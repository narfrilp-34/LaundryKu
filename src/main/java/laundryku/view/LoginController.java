package laundryku.view;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Stage;
import laundryku.dao.UserDao;
import laundryku.model.User;
import laundryku.util.Sesi;

public class LoginController {
    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private Label lblPesan;

    private final UserDao userDao = new UserDao();

    @FXML
    private void login() {
        try {
            User user = userDao.login(txtUser.getText(), txtPass.getText());
            if (user != null) {
                Sesi.setUser(user);
                Parent main = FXMLLoader.load(getClass().getResource("/laundryku/main.fxml"));
                txtUser.getScene().setRoot(main);
            } else {
                lblPesan.setText("Username atau password salah");
            }
        } catch (SQLException e) {
            lblPesan.setText("Gagal terhubung ke database: " + e.getMessage());
        } catch (Exception e) {
            lblPesan.setText("Gagal membuka menu: " + e.getMessage());
        }
    }

    @FXML
    private void keRegister() throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/laundryku/register.fxml"));
        Stage stage = (Stage) txtUser.getScene().getWindow();
        stage.getScene().setRoot(root);
    }
}