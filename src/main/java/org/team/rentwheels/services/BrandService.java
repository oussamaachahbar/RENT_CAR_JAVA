package org.team.rentwheels.services;

import org.team.rentwheels.models.Brand;
import org.team.rentwheels.repositories.BrandRepository;
import org.team.rentwheels.repositories.implementations.BrandRepositoryImpl;

import java.sql.SQLException;
import java.util.List;

public class BrandService {

    private final BrandRepository brandRepository;

    public BrandService() {
        this.brandRepository = new BrandRepositoryImpl();
    }

    public void addBrand(Brand brand) throws SQLException {
        if (brandRepository.isBrandExists(brand.getName(), brand.getAgency().getAgencyId())) {
            throw new IllegalArgumentException("Cette marque existe déjà dans votre agence.");
        }
        brandRepository.addBrand(brand);
    }

    public List<Brand> getAllBrands(int agencyId) throws SQLException {
        return brandRepository.getAllBrands(agencyId);
    }

    public void updateBrand(int id, Brand updatedBrand) throws SQLException {
        brandRepository.updateBrand(id, updatedBrand);
    }

    public void deleteBrand(int id) throws SQLException {
        if (brandRepository.hasVehicles(id)) {
            throw new IllegalStateException("Impossible de supprimer : des véhicules sont rattachés à cette marque.");
        }
        brandRepository.DeleteBrandById(id);
    }

    public Brand getBrandByName(String name, int agencyId) throws SQLException {
        return brandRepository.getBrandByName(name, agencyId);
    }
}