package org.team.rentwheels.queries;

public class BrandQuery {
    public static final String ADD_BRAND_QUERY = "INSERT INTO brands (agency_id, name, country, logo, description) VALUES (?, ?, ?, ?, ?)";
    public static final String GET_BRAND_BY_NAME = "SELECT * FROM brands WHERE name = ? AND agency_id = ?";
    public static final String DELETE_BRAND_BY_ID = "DELETE FROM brands WHERE brand_id = ?";
    public static final String GET_ALL_BRANDS = "SELECT * FROM brands WHERE agency_id = ?";
    public static final String UPDATE_BRAND_WHERE_ID = "UPDATE brands SET name=?, country=?, logo=?, description=? WHERE brand_id=?";
    public static final String CHECK_IF_BRAND_EXISTS = "SELECT COUNT(*) FROM brands WHERE name=? AND agency_id=?";
    public static final String CHECK_BRAND_HAS_VEHICLES = "SELECT COUNT(*) FROM vehicles WHERE brand_id = ?";
    public static final String GET_BRANDS_BY_AGENCY_ID = "SELECT brand_id, name FROM brands WHERE agency_id = ?";
}