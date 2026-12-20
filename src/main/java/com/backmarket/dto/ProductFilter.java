package com.backmarket.dto;

import java.util.List;

/**
 * Search criteria for GET /products. Every field is optional; null / empty means "do not filter".
 */
public record ProductFilter(
        String search,
        List<Integer> categories,
        List<Integer> brands,
        List<String> tags,
        List<String> colors,
        List<Integer> storages,
        Integer minPrice,
        Integer maxPrice,
        Integer status,
        String sort,
        Integer limit,
        Integer page
) {
}
