package org.team.rentwheels.controllers.Document;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.Document;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.DocumentType;
import org.team.rentwheels.models.enums.LicenseCategory;
import org.team.rentwheels.services.DocumentService;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class ClientDocumentController implements Initializable {

    @FXML private Label cinStatusLabel;
    @FXML private Label licenseStatusLabel;
    @FXML private Button viewCinBtn;
    @FXML private Button viewLicenseBtn;
    @FXML private Button uploadCINBtn;
    @FXML private Button uploadLicenseBtn;
    @FXML private ComboBox<LicenseCategory> licenseCategoryCombo;
    @FXML private DatePicker licenseExpiryDatePicker;

    private final DocumentService documentService = new DocumentService();
    private User currentUser;
    private Document currentCin;
    private Document currentLicense;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentUser = LoginController.getCurrentUser();
        licenseCategoryCombo.getItems().setAll(LicenseCategory.values());
        loadExistingDocuments();
    }

    private void loadExistingDocuments() {
        try {
            currentCin = documentService.getDocumentByUserAndType(currentUser.getUserId(), DocumentType.CIN_PASSPORT);
            currentLicense = documentService.getDocumentByUserAndType(currentUser.getUserId(), DocumentType.DRIVERS_LICENSE);

            if (currentCin == null) {
                cinStatusLabel.setText("Non fournie ❌");
                cinStatusLabel.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 13px;");
                viewCinBtn.setVisible(false);
                viewCinBtn.setManaged(false);
            } else if (currentCin.isVerified()) {
                cinStatusLabel.setText("Vérifiée ✅");
                cinStatusLabel.setStyle("-fx-text-fill: #2ECC71; -fx-font-size: 13px;");
                viewCinBtn.setVisible(true);
                viewCinBtn.setManaged(true);
            } else {
                cinStatusLabel.setText("En attente de vérification ⏳");
                cinStatusLabel.setStyle("-fx-text-fill: #F39C12; -fx-font-size: 13px;");
                viewCinBtn.setVisible(true);
                viewCinBtn.setManaged(true);
            }
            if (currentLicense == null) {
                licenseStatusLabel.setText("Non fourni ❌");
                licenseStatusLabel.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 13px;");
                viewLicenseBtn.setVisible(false);
                viewLicenseBtn.setManaged(false);
            } else if (currentLicense.isVerified()) {
                licenseStatusLabel.setText("Vérifié ✅");
                licenseStatusLabel.setStyle("-fx-text-fill: #2ECC71; -fx-font-size: 13px;");
                viewLicenseBtn.setVisible(true);
                viewLicenseBtn.setManaged(true);
            } else {
                licenseStatusLabel.setText("En attente de vérification ⏳");
                licenseStatusLabel.setStyle("-fx-text-fill: #F39C12; -fx-font-size: 13px;");
                viewLicenseBtn.setVisible(true);
                viewLicenseBtn.setManaged(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void uploadCIN() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images/PDF", "*.png", "*.jpg", "*.jpeg", "*.pdf"));
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            try {
                Document d = new Document();
                d.setUser(currentUser);
                d.setDocumentType(DocumentType.CIN_PASSPORT);
                d.setFilePath(file.toURI().toString());
                d.setVerified(false);
                documentService.addDocument(d);
                loadExistingDocuments();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    @FXML
    void uploadLicense() {
        if (licenseCategoryCombo.getValue() == null || licenseExpiryDatePicker.getValue() == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Veuillez choisir la catégorie et la date d'expiration du permis.");
            alert.showAndWait();
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images/PDF", "*.png", "*.jpg", "*.jpeg", "*.pdf"));
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            try {
                Document d = new Document();
                d.setUser(currentUser);
                d.setDocumentType(DocumentType.DRIVERS_LICENSE);
                d.setFilePath(file.toURI().toString());
                d.setLicenseCategory(licenseCategoryCombo.getValue());
                d.setExpiryDate(licenseExpiryDatePicker.getValue());
                d.setVerified(false);
                documentService.addDocument(d);
                loadExistingDocuments();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }
    @FXML
    void viewCIN() {
        openFile(currentCin);
    }

    @FXML
    void viewLicense() {
        openFile(currentLicense);
    }

    private void openFile(Document document) {
        if (document == null || document.getFilePath() == null) return;

        try {
            File file = new File(new URI(document.getFilePath()));
            if (file.exists()) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                } else {
                    System.err.println("Le bureau n'est pas supporté sur ce système.");
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Le fichier n'existe plus à cet emplacement.");
                alert.showAndWait();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Erreur lors de l'ouverture du fichier : " + e.getMessage());
            alert.showAndWait();
        }
    }
}