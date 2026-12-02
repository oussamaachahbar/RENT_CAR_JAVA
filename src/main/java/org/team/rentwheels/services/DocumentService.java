package org.team.rentwheels.services;

import org.team.rentwheels.models.Document;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.DocumentType;
import org.team.rentwheels.repositories.DocumentRepository;
import org.team.rentwheels.repositories.implementations.DocumentRepositoryImpl;

import java.sql.SQLException;
import java.util.List;

public class DocumentService {
    private final DocumentRepository documentRepository = new DocumentRepositoryImpl();

    public void addDocument(Document document) throws SQLException {
        documentRepository.addDocument(document);
    }

    public void updateDocument(Document document) throws SQLException {
        documentRepository.updateDocument(document);
    }

    public void deleteDocument(int documentId) throws SQLException {
        documentRepository.deleteDocument(documentId);
    }

    public Document getDocumentById(int documentId) throws SQLException {
        return documentRepository.getDocumentById(documentId);
    }

    public List<Document> getDocumentsByUserId(int userId) throws SQLException {
        return documentRepository.getDocumentsByUserId(userId);
    }

    public Document getDocumentByUserAndType(int userId, DocumentType type) throws SQLException {
        return documentRepository.getDocumentByUserAndType(userId, type);
    }


    public void verifyDocument(int documentId, boolean verified) throws SQLException {
        documentRepository.verifyDocument(documentId, verified);
    }


    public boolean areDocumentsVerified(int userId) throws SQLException {
        Document cin = getDocumentByUserAndType(userId, DocumentType.CIN_PASSPORT);
        Document license = getDocumentByUserAndType(userId, DocumentType.DRIVERS_LICENSE);

        return cin != null && cin.isVerified() && license != null && license.isVerified();
    }

    public List<Document> getAllPendingDocuments() throws SQLException {
        return documentRepository.getAllPendingDocuments();
    }
}