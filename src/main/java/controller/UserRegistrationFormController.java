package controller;

import com.jfoenix.controls.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;
import utill.CrudUtil;
import utill.SessionManager;
import utill.ValidationUtil;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class UserRegistrationFormController implements Initializable {

    public JFXTextField txtUserName, txtEmail;
    public JFXPasswordField txtUserPassword, txtConformUserPassword;
    public JFXComboBox<String> cmbUserType;
    public JFXButton btnCreate;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // allow first user registration if no users exist in database
        // after that, only admin can register new users
        try {
            java.sql.ResultSet rs = CrudUtil.execute("SELECT COUNT(*) as cnt FROM `user`");
            if (rs.next() && rs.getInt("cnt") > 0) {
                // users exist - check if current user is admin
                if (!SessionManager.getInstance().isAdmin()) {
                    btnCreate.setDisable(true);
                    new Alert(Alert.AlertType.WARNING, "Only Admin can register new users !").show();
                }
            }
            // if no users exist, allow registration (first time setup)
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void btnCreateOnAction(ActionEvent event) {
        // check admin access (skip check if no users exist - first time setup)
        try {
            java.sql.ResultSet rs = CrudUtil.execute("SELECT COUNT(*) as cnt FROM `user`");
            if (rs.next() && rs.getInt("cnt") > 0 && !SessionManager.getInstance().isAdmin()) {
                new Alert(Alert.AlertType.ERROR, "Only Admin can register new users !").show();
                return;
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        // basic validation
        if (txtUserName.getText().isEmpty() ||
                txtEmail.getText().isEmpty() ||
                txtUserPassword.getText().isEmpty() ||
                txtConformUserPassword.getText().isEmpty() ||
                cmbUserType.getValue() == null) {
            new Alert(Alert.AlertType.ERROR, "Please fill all fields!").show();
            return;
        }

        // email validation
        if (!ValidationUtil.isValidEmail(txtEmail.getText())) {
            new Alert(Alert.AlertType.ERROR, "Please enter a valid email !").show();
            return;
        }

        // password validation - 8+ chars with numbers, letters, symbols
        if (!ValidationUtil.isValidPassword(txtUserPassword.getText())) {
            new Alert(Alert.AlertType.ERROR, "Password must be 8+ characters with at least one letter, one number, and one symbol !").show();
            return;
        }

        if (!txtUserPassword.getText().equals(txtConformUserPassword.getText())) {
            new Alert(Alert.AlertType.ERROR, "Passwords do not match!").show();
            return;
        }

        try {
            boolean isSaved = CrudUtil.execute(
                    "INSERT INTO `user`(user_name, email, password, user_type) VALUES (?, ?, ?, ?)",
                    txtUserName.getText(),
                    txtEmail.getText(),
                    BCrypt.hashpw(txtUserPassword.getText(), BCrypt.gensalt(12)),
                    cmbUserType.getValue()
            );
            if (isSaved) {
                new Alert(Alert.AlertType.INFORMATION, "User created successfully!").show();
                clearFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to create user!").show();
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    private void clearFields() {
        txtUserName.clear();
        txtEmail.clear();
        txtUserPassword.clear();
        txtConformUserPassword.clear();
        cmbUserType.getSelectionModel().clearSelection();
    }

    public void backBtnOnAction(ActionEvent actionEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/view/login_form.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));

            // Close current window
            Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            currentStage.close();

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
