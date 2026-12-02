package org.team.rentwheels.repositories;

import org.team.rentwheels.models.Document;
import org.team.rentwheels.models.enums.DocumentType;
import java.sql.SQLException;
import java.util.List;

public interface DocumentRepository {
    void addDocument(Document document) throws SQLException;
    void updateDocument(Document document) throws SQLException;
    void deleteDocument(int documentId) throws SQLException;
    Document getDocumentById(int documentId) throws SQLException;
    List<Document> getDocumentsByUserId(int userId) throws SQLException;
    Document getDocumentByUserAndType(int userId, DocumentType type) throws SQLException;
    void verifyDocument(int documentId, boolean verified) throws SQLException;
    List<Document> getAllPendingDocuments() throws SQLException;

}