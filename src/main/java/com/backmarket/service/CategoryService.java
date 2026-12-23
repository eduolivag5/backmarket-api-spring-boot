package com.backmarket.service;

import com.backmarket.dto.PagedResult;
import com.backmarket.entity.Category;
import com.backmarket.repository.CategoryRepository;
import com.backmarket.util.Pagination;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public PagedResult<Category> getCategories(String search, Integer limit, Integer page) {
        String term = search == null ? "" : search.trim().toLowerCase();
        List<Category> filtered = categoryRepository.findAll(Sort.by("id")).stream()
                .filter(c -> term.isEmpty()
                        || (c.getCategory() != null && c.getCategory().toLowerCase().contains(term)))
                .toList();
        return Pagination.apply(filtered, limit, page);
    }

    public Optional<Category> getCategoryById(int id){
        return categoryRepository.findById(id);
    }

}
