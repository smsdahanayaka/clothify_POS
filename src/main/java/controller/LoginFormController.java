package controller;

import com.jfoenix.controls.JFXPasswordField;
import com.jfoenix.controls.JFXTextField;
import entity.User;
import utill.CrudUtil;
import javafx.event.ActionEvent;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.ResultSet;
import java.sql.SQLException;


public class LoginFormController {
    public JFXTextField txtEmail;
    public JFXPasswordField txtPassword;
    public AnchorPane root;

    // FUNCTION OF LOGIN BTN ACTION
    public void btnLoginOnAction(ActionEvent actionEvent) {
        User user = getLogInUser();
        if (user!=null){
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/view/dash_bord_form.fxml"));
              // fxmlLoader.setControllerFactory(controllerClass -> new DashBordFormController(user));
                Parent root1 = (Parent) fxmlLoader.load();
                Stage stage = new Stage();
                stage.setScene(new Scene(root1));
                // Get the current window
                Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
                // Close the previous window
                currentStage.close();
                stage.setResizable(false);
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }else {
            new Alert(Alert.AlertType.ERROR, "Your Password or Email incorrect try again!").show();
        }


    }

    // FUNCTION OF CHECK IS VALID USER OR NOT
    public User getLogInUser() {
        try {
            // First, get the user by email
            ResultSet rst = CrudUtil.execute("SELECT * FROM user WHERE email = ? AND (user_type = 'Admin' OR user_type = 'User');",
                    txtEmail.getText());

            if (rst.next()) {
                String hashedPassword = rst.getString("password"); // Get hashed password from DB
                String enteredPassword = txtPassword.getText();    // Password user entered

                // Check if password matches
                if (BCrypt.checkpw(enteredPassword, hashedPassword)) {
                    // If password is correct → return User object
                    return new User(
                            rst.getInt("id"),
                            rst.getString("user_name"),
                            rst.getString("email"),
                            hashedPassword,
                            rst.getString("user_type")
                    );
                } else {
                    System.out.println("Password does not match!");
                    return null;
                }
            } else {
                System.out.println("User not found!");
                return null;
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public void lblMouseClickOnAction(MouseEvent mouseEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/view/forgot_password_form.fxml"));
            Parent root1 = (Parent) fxmlLoader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root1));
            // Get the current window
            Stage currentStage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
            // Close the previous window
            currentStage.close();
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void lblRegisterMouseClickOnAction(MouseEvent mouseEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/view/user_registration_form.fxml"));
            Parent root1 = (Parent) fxmlLoader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root1));
            // Get the current window
            Stage currentStage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
            // Close the previous window
            currentStage.close();
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
