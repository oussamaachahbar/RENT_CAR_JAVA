package org.team.rentwheels.controllers.Document;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.Document;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.Role;
import org.team.rentwheels.services.DocumentService;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class DocumentController implements Initializable {

    @FXML private TableView<Document> documentTable;
    @FXML private TableColumn<Document, Integer> colId;
    @FXML private TableColumn<Document, String> colType;
    @FXML private TableColumn<Document, String> colFilePath;
    @FXML private TableColumn<Document, String> colLicenseCategory;
    @FXML private TableColumn<Document, String> colExpiryDate;
    @FXML private TableColumn<Document, Boolean> colVerified;

    private final DocumentService documentService = new DocumentService();
    private User currentUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentUser = LoginController.getCurrentUser();

        colId.setCellValueFactory(new PropertyValueFactory<>("documentId"));
        colType.setCellValueFactory(new PropertyValueFactory<>("documentType"));
        colFilePath.setCellValueFactory(new PropertyValueFactory<>("filePath"));
        colLicenseCategory.setCellValueFactory(new PropertyValueFactory<>("licenseCategory"));
        colExpiryDate.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));
        colVerified.setCellValueFactory(new PropertyValueFactory<>("verified"));

        loadDocuments();
    }

    private void loadDocuments() {
        if (currentUser == null) return;
        try {
            List<Document> documents;
            if (currentUser.getRole() == Role.ADMIN) {
                documents = documentService.getAllPendingDocuments();
            } else {
                documents = documentService.getDocumentsByUserId(currentUser.getUserId());
            }
            documentTable.setItems(FXCollections.observableArrayList(documents));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML
    void verifySelectedDocument() {
        Document selected = documentTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                documentService.verifyDocument(selected.getDocumentId(), true);
                loadDocuments();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    @FXML
    void rejectSelectedDocument() {
        Document selected = documentTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                documentService.verifyDocument(selected.getDocumentId(), false);
                loadDocuments();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}