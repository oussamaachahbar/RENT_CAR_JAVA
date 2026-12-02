package org.team.rentwheels.repositories.implementations;

import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.models.Brand;
import org.team.rentwheels.repositories.BrandRepository;
import org.team.rentwheels.queries.BrandQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BrandRepositoryImpl implements BrandRepository {

    @Override
    public void addBrand(Brand brand) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BrandQuery.ADD_BRAND_QUERY)) {
            ps.setInt(1, brand.getAgency().getAgencyId());
            ps.setString(2, brand.getName());
            ps.setString(3, brand.getCountry());
            ps.setString(4, brand.getLogo());
            ps.setString(5, brand.getDescription());
            ps.executeUpdate();
        }
    }

    @Override
    public Brand getBrandByName(String brandName, int agencyId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BrandQuery.GET_BRAND_BY_NAME)) {
            ps.setString(1, brandName);
            ps.setInt(2, agencyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapBrand(rs);
            }
        }
        return null;
    }

    @Override
    public List<Brand> getAllBrands(int agencyId) throws SQLException {
        List<Brand> brands = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BrandQuery.GET_ALL_BRANDS)) {
            ps.setInt(1, agencyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) brands.add(mapBrand(rs));
            }
        }
        return brands;
    }

    @Override
    public void DeleteBrandById(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BrandQuery.DELETE_BRAND_BY_ID)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void updateBrand(int id, Brand updatedBrand) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BrandQuery.UPDATE_BRAND_WHERE_ID)) {
            ps.setString(1, updatedBrand.getName());
            ps.setString(2, updatedBrand.getCountry());
            ps.setString(3, updatedBrand.getLogo());
            ps.setString(4, updatedBrand.getDescription());
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean isBrandExists(String name, int agencyId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BrandQuery.CHECK_IF_BRAND_EXISTS)) {
            ps.setString(1, name);
            ps.setInt(2, agencyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public boolean hasVehicles(int brandId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BrandQuery.CHECK_BRAND_HAS_VEHICLES)) {
            ps.setInt(1, brandId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Brand mapBrand(ResultSet rs) throws SQLException {
        Brand brand = new Brand();
        brand.setBrandId(rs.getInt("brand_id"));
        brand.setName(rs.getString("name"));
        brand.setCountry(rs.getString("country"));
        brand.setLogo(rs.getString("logo"));
        brand.setDescription(rs.getString("description"));
        return brand;
    }
}