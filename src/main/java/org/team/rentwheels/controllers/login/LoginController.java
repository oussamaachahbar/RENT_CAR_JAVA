package org.team.rentwheels.controllers.login;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.Role;
import org.team.rentwheels.services.UserService;
import org.team.rentwheels.utils.StageManager;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    private final UserService userService;
    private static User currentUser;

    @FXML private Button cancelBtn;
    @FXML private Label loginMessageLabel;
    @FXML private TextField emailTextField; // Anciennement userNameTextField
    @FXML private PasswordField passwordPasswordField;

    public LoginController() {
        this.userService = new UserService();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public void loginButtonOnAction(ActionEvent event) {
        String email = emailTextField.getText();
        String password = passwordPasswordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            loginMessageLabel.setText("Veuillez entrer votre email et mot de passe.");
            return;
        }

        try {
            User user = userService.login(email, password);

            if (user != null) {
                currentUser = user;

                if (user.isBlocked()) {
                    loginMessageLabel.setText("Votre compte est bloqué. Contactez une agence.");
                    return;
                }
                if (user.getRole() == Role.ADMIN || user.getRole() == Role.AGENCY) {
                    StageManager.replace("/fxml/MainActivity/mainActivity.fxml", true, 1150, 600);
                } else if (user.getRole() == Role.CUSTOMER) {
                    StageManager.replace("/fxml/MainActivity/mainActivityclient.fxml", true, 1150, 600);
                }
            } else {
                loginMessageLabel.setText("Email ou mot de passe incorrect.");
            }
        } catch (SQLException | IOException e) {
            loginMessageLabel.setText("Erreur de connexion au serveur.");
            e.printStackTrace();
        }
    }

    public void cancelButtonOnAction(ActionEvent event) {
        Stage stage = (Stage) cancelBtn.getScene().getWindow();
        stage.close();
    }

    @FXML
    void inscrirebutton(ActionEvent event) {
        try {
            StageManager.replace("/fxml/Login/inscrire.fxml", true, 960, 530);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}