package org.team.rentwheels.repositories.implementations;

import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.models.Document;
import org.team.rentwheels.models.enums.DocumentType;
import org.team.rentwheels.models.enums.LicenseCategory;
import org.team.rentwheels.repositories.DocumentRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DocumentRepositoryImpl implements DocumentRepository {

    @Override
    public void addDocument(Document d) throws SQLException {
        String sql = "INSERT INTO documents (user_id, document_type, file_path, license_category, expiry_date, verified) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getUser().getUserId());
            ps.setString(2, d.getDocumentType().name());
            ps.setString(3, d.getFilePath());

            if (d.getLicenseCategory() != null) {
                ps.setString(4, d.getLicenseCategory().name());
            } else {
                ps.setNull(4, java.sql.Types.VARCHAR);
            }

            if (d.getExpiryDate() != null) {
                ps.setDate(5, Date.valueOf(d.getExpiryDate()));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }

            ps.setBoolean(6, d.isVerified());
            ps.executeUpdate();
        }
    }

    @Override
    public void updateDocument(Document d) throws SQLException {
        String sql = "UPDATE documents SET file_path=?, license_category=?, expiry_date=?, verified=? WHERE document_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getFilePath());

            if (d.getLicenseCategory() != null) {
                ps.setString(2, d.getLicenseCategory().name());
            } else {
                ps.setNull(2, java.sql.Types.VARCHAR);
            }

            if (d.getExpiryDate() != null) {
                ps.setDate(3, Date.valueOf(d.getExpiryDate()));
            } else {
                ps.setNull(3, java.sql.Types.DATE);
            }

            ps.setBoolean(4, d.isVerified());
            ps.setInt(5, d.getDocumentId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteDocument(int documentId) throws SQLException {
        String sql = "DELETE FROM documents WHERE document_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, documentId);
            ps.executeUpdate();
        }
    }

    @Override
    public Document getDocumentById(int documentId) throws SQLException {
        String sql = "SELECT * FROM documents WHERE document_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, documentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapDocument(rs);
        }
        return null;
    }

    @Override
    public List<Document> getDocumentsByUserId(int userId) throws SQLException {
        List<Document> list = new ArrayList<>();
        String sql = "SELECT * FROM documents WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapDocument(rs));
        }
        return list;
    }

    @Override
    public Document getDocumentByUserAndType(int userId, DocumentType type) throws SQLException {
        String sql = "SELECT * FROM documents WHERE user_id = ? AND document_type = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, type.name());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapDocument(rs);
        }
        return null;
    }

    @Override
    public void verifyDocument(int documentId, boolean verified) throws SQLException {
        String sql = "UPDATE documents SET verified = ? WHERE document_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, verified);
            ps.setInt(2, documentId);
            ps.executeUpdate();
        }
    }

    private Document mapDocument(ResultSet rs) throws SQLException {
        Document d = new Document();
        d.setDocumentId(rs.getInt("document_id"));
        d.setDocumentType(DocumentType.valueOf(rs.getString("document_type")));
        d.setFilePath(rs.getString("file_path"));

        if (rs.getString("license_category") != null) {
            d.setLicenseCategory(LicenseCategory.valueOf(rs.getString("license_category")));
        }

        if (rs.getDate("expiry_date") != null) {
            d.setExpiryDate(rs.getDate("expiry_date").toLocalDate());
        }

        d.setVerified(rs.getBoolean("verified"));
        return d;
    }
    @Override
    public List<Document> getAllPendingDocuments() throws SQLException {
        List<Document> list = new ArrayList<>();

        String sql = "SELECT * FROM documents WHERE verified = false";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Document d = new Document();
                d.setDocumentId(rs.getInt("document_id"));
                d.setDocumentType(org.team.rentwheels.models.enums.DocumentType.valueOf(rs.getString("document_type")));
                d.setFilePath(rs.getString("file_path"));

                if (rs.getString("license_category") != null) {
                    d.setLicenseCategory(org.team.rentwheels.models.enums.LicenseCategory.valueOf(rs.getString("license_category")));
                }
                if (rs.getDate("expiry_date") != null) {
                    d.setExpiryDate(rs.getDate("expiry_date").toLocalDate());
                }

                d.setVerified(rs.getBoolean("verified"));
                list.add(d);
            }
        }
        return list;
    }
}