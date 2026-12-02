package org.team.rentwheels.repositories;

import org.team.rentwheels.models.Brand;
import java.sql.SQLException;
import java.util.List;

public interface BrandRepository {
    void addBrand(Brand brand) throws SQLException;
    Brand getBrandByName(String brandName, int agencyId) throws SQLException;
    List<Brand> getAllBrands(int agencyId) throws SQLException;
    void DeleteBrandById(int id) throws SQLException;
    void updateBrand(int id, Brand updatedBrand) throws SQLException;
    boolean isBrandExists(String name, int agencyId) throws SQLException;
    boolean hasVehicles(int brandId) throws SQLException; // RÈGLE PDF
}