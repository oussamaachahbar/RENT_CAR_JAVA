package org.team.rentwheels.controllers.custumer;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.Agency;
import org.team.rentwheels.models.User;
import org.team.rentwheels.utils.StageManager;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class maincostumercontroller implements Initializable {

    private static final int width = 1200, height = 600;
    private User currentUser;
    private boolean editMode = false;

    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Text usernametxt;

    @FXML private ComboBox<Agency> agencyComboBox;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentUser = LoginController.getCurrentUser();
        if (currentUser != null) {
            if (usernametxt != null) usernametxt.setText(currentUser.getFullName());

            loadAgencies();
            fetchDataFromDatabase();
            setEditMode(false);
        }
    }

    private void loadAgencies() {
        if (agencyComboBox == null) return;

        agencyComboBox.getItems().clear();
        String sql = "SELECT agency_id, name FROM agencies"; // Vérifie le nom de ta table agences

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Agency a = new Agency();
                a.setAgencyId(rs.getInt("agency_id"));
                a.setName(rs.getString("name"));
                agencyComboBox.getItems().add(a);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors du chargement des agences : " + e.getMessage());
        }
    }

    private void fetchDataFromDatabase() {
        if (currentUser == null) return;

        String sql = "SELECT full_name, email, phone, agency_id FROM users WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                if (fullNameField != null) fullNameField.setText(rs.getString("full_name"));
                if (emailField != null) emailField.setText(rs.getString("email"));
                if (phoneField != null) phoneField.setText(rs.getString("phone"));

                int agencyId = rs.getInt("agency_id");
                if (agencyComboBox != null && agencyId > 0) {
                    for (Agency a : agencyComboBox.getItems()) {
                        if (a.getAgencyId() == agencyId) {
                            agencyComboBox.getSelectionModel().select(a);
                            break;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors du chargement du profil : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setEditMode(boolean enable) {
        this.editMode = enable;

        if (fullNameField != null) fullNameField.setEditable(enable);
        if (emailField != null) emailField.setEditable(enable);
        if (phoneField != null) phoneField.setEditable(enable);
        if (agencyComboBox != null) agencyComboBox.setDisable(!enable);

        if (saveButton != null) {
            saveButton.setVisible(enable);
            saveButton.setManaged(enable);
        }
        if (cancelButton != null) {
            cancelButton.setVisible(enable);
            cancelButton.setManaged(enable);
        }
    }

    @FXML
    void enableEditMode() {
        setEditMode(true);
    }

    @FXML
    void saveProfile(ActionEvent event) {
        if (!editMode) return;

        String newName = fullNameField.getText();
        String newEmail = emailField.getText();
        String newPhone = phoneField.getText();
        Agency selectedAgency = agencyComboBox.getSelectionModel().getSelectedItem();

        if (newName == null || newName.trim().isEmpty() || newEmail == null || newEmail.trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Le nom et l'email sont obligatoires.", ButtonType.OK);
            alert.showAndWait();
            return;
        }

        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, agency_id = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newName);
            ps.setString(2, newEmail);
            ps.setString(3, newPhone);

            if (selectedAgency != null) {
                ps.setInt(4, selectedAgency.getAgencyId());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER); // Si aucune agence sélectionnée
            }

            ps.setInt(5, currentUser.getUserId());
            int rows = ps.executeUpdate();

            if (rows > 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Profil mis à jour avec succès !", ButtonType.OK);
                alert.showAndWait();

                // Mettre à jour l'objet en mémoire
                currentUser.setFullName(newName);
                currentUser.setEmail(newEmail);
                currentUser.setPhone(newPhone);
                if (selectedAgency != null) currentUser.setAgency(selectedAgency);

                if (usernametxt != null) usernametxt.setText(newName);
                setEditMode(false);
            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de la sauvegarde : " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR, "Erreur lors de la mise à jour du profil.", ButtonType.OK);
            alert.showAndWait();
        }
    }

    @FXML
    void cancelEdit(ActionEvent event) {
        fetchDataFromDatabase(); // Recharger les données originales
        setEditMode(false);
    }

    @FXML void dashPaneAction(MouseEvent event) { navigate("/fxml/MainActivity/mainActivityclient.fxml"); }
    @FXML void bookingAct(ActionEvent event) { navigate("/fxml/Reservation/reservationclient.fxml"); }
    @FXML void BrandAction(ActionEvent event) { navigate("/fxml/Brand/mainbrand.fxml"); }
    @FXML void DashboardCarAction(ActionEvent event) { navigate("/fxml/Cars/maincar.fxml"); }
    @FXML void logOutAct(ActionEvent event) { navigate("/fxml/Login/login.fxml"); }
    @FXML void logoutEvent(MouseEvent event) { navigate("/fxml/Login/login.fxml"); }

    private void navigate(String fxmlPath) {
        try { StageManager.replace(fxmlPath, true, width, height); }
        catch (IOException e) { e.printStackTrace(); }
    }
}