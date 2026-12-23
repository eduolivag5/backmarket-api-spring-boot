package com.backmarket.service;

import com.backmarket.dto.PagedResult;
import com.backmarket.entity.Brand;
import com.backmarket.repository.BrandRepository;
import com.backmarket.util.Pagination;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrandService {

    @Autowired
    private BrandRepository brandRepository;

    /* GET */
    public PagedResult<Brand> getBrands(List<Integer> categories, String search, Integer limit, Integer page) {
        String term = search == null ? "" : search.trim().toLowerCase();
        List<Brand> filtered = brandRepository.findAll(Sort.by("id")).stream()
                .filter(b -> categories.isEmpty() || categories.contains(b.getCategory()))
                .filter(b -> term.isEmpty()
                        || (b.getMarca() != null && b.getMarca().toLowerCase().contains(term)))
                .toList();
        return Pagination.apply(filtered, limit, page);
    }

    /* POST */
    public Brand createBrand(Brand brand) {
        brand.setId(null);
        return brandRepository.save(brand);
    }

    /* PUT */
    public Brand updateBrand(Brand brand) {
        Brand existing = brandRepository.findById(brand.getId())
                            .orElseThrow(() -> new RuntimeException("Brand not found."));

        existing.setMarca(brand.getMarca());
        return brandRepository.save(existing);
    }

    /* DELETE */
    public void deleteBrand(Integer id) {
        if (!brandRepository.existsById(id)) {
            throw new RuntimeException("Brand not found.");
        }
        brandRepository.deleteById(id);
    }

}
