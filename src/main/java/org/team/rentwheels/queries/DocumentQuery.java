package org.team.rentwheels.queries;

public class DocumentQuery {
    public static final String GET_PENDING_DOCUMENTS_BY_AGENCY =
            "SELECT d.*, u.full_name as customer_name " +
                    "FROM documents d " +
                    "JOIN users u ON d.user_id = u.user_id " +
                    "WHERE u.agency_id = ? ";

    public static final String UPDATE_DOCUMENT_STATUS =
            "UPDATE documents SET verified = ? WHERE document_id = ?";
}