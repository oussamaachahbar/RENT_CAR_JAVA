package org.team.rentwheels.queries;

public class UserQuery {
    public static final String GET_USER_BY_EMAIL = "SELECT * FROM users WHERE email = ?";
    public static final String INSERT_USER = "INSERT INTO users (full_name, email, phone, password_hash, role, agency_id) VALUES (?, ?, ?, ?, ?, ?)";
    public static final String INSERT_AGENCY = "INSERT INTO agencies (name, address, email, phone) VALUES (?, ?, ?, ?)";
    public static final String UPDATE_USER_PROFILE = "UPDATE users SET full_name=?, email=?, phone=?, password_hash=? WHERE user_id=?";
    public static final String GET_USER_BY_ID = "SELECT * FROM users WHERE user_id=?";
}