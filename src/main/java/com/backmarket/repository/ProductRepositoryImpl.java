package com.backmarket.repository;

import com.backmarket.dto.PagedResult;
import com.backmarket.dto.ProductFilter;
import com.backmarket.entity.Product;
import com.backmarket.util.Pagination;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Builds the products search query dynamically so only the filters actually sent are applied.
 * Picked up automatically by Spring Data as the implementation of {@link ProductRepositoryCustom}.
 */
public class ProductRepositoryImpl implements ProductRepositoryCustom {

    private static final String MIN_PRICE_SUBQUERY =
            "(SELECT MIN(pr.price) FROM prices_v2 pr WHERE pr.id_product = p.id)";

    private static final Map<String, String> SORTS = Map.of(
            "newest", "p.created_at DESC NULLS LAST",
            "oldest", "p.created_at ASC NULLS LAST",
            "name_asc", "p.name ASC",
            "name_desc", "p.name DESC",
            "price_asc", MIN_PRICE_SUBQUERY + " ASC NULLS LAST",
            "price_desc", MIN_PRICE_SUBQUERY + " DESC NULLS LAST"
    );

    public static final String SORT_OPTIONS = "newest, oldest, name_asc, name_desc, price_asc, price_desc";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @SuppressWarnings("unchecked")
    public PagedResult<Product> search(ProductFilter f) {
        StringBuilder where = new StringBuilder(" FROM products_v2 p WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();
        appendFilters(f, where, params);

        String sql = "SELECT p.*" + where + " ORDER BY " + resolveSort(f.sort()) + ", p.id";
        Query query = entityManager.createNativeQuery(sql, Product.class);
        params.forEach(query::setParameter);

        if (f.limit() != null) {
            query.setFirstResult(Pagination.offset(f.limit(), f.page()));
            query.setMaxResults(f.limit());
        }
        List<Product> items = query.getResultList();

        Query countQuery = entityManager.createNativeQuery("SELECT COUNT(*)" + where);
        params.forEach(countQuery::setParameter);
        long total = ((Number) countQuery.getSingleResult()).longValue();

        return new PagedResult<>(items, total);
    }

    /** Appends the WHERE conditions for the filters actually sent, filling in their parameters. */
    private static void appendFilters(ProductFilter f, StringBuilder sql, Map<String, Object> params) {

        // Free text: every word must appear in name or name_short (case insensitive)
        List<String> words = f.search() == null ? List.of()
                : List.of(f.search().trim().split("\\s+"));
        int i = 0;
        for (String word : words) {
            if (word.isBlank()) continue;
            String key = "w" + i++;
            sql.append(" AND (p.name ILIKE :").append(key)
               .append(" ESCAPE '\\' OR p.name_short ILIKE :").append(key).append(" ESCAPE '\\')");
            params.put(key, "%" + escapeLike(word) + "%");
        }

        if (notEmpty(f.categories())) {
            sql.append(" AND p.category IN (:categories)");
            params.put("categories", f.categories());
        }
        if (notEmpty(f.brands())) {
            sql.append(" AND p.brand IN (:brands)");
            params.put("brands", f.brands());
        }
        if (notEmpty(f.tags())) {
            sql.append(" AND p.tags && CAST(:tags AS text[])");
            params.put("tags", f.tags().toArray(String[]::new));
        }
        if (notEmpty(f.colors())) {
            sql.append(" AND p.colors && CAST(:colors AS text[])");
            params.put("colors", f.colors().toArray(String[]::new));
        }
        if (notEmpty(f.storages())) {
            sql.append(" AND p.storages && CAST(:storages AS integer[])");
            params.put("storages", f.storages().toArray(Integer[]::new));
        }

        // Price / status filters: the product must have at least one price row matching all of them
        if (f.minPrice() != null || f.maxPrice() != null || f.status() != null) {
            sql.append(" AND EXISTS (SELECT 1 FROM prices_v2 pr WHERE pr.id_product = p.id");
            if (f.minPrice() != null) {
                sql.append(" AND pr.price >= :minPrice");
                params.put("minPrice", f.minPrice());
            }
            if (f.maxPrice() != null) {
                sql.append(" AND pr.price <= :maxPrice");
                params.put("maxPrice", f.maxPrice());
            }
            if (f.status() != null) {
                sql.append(" AND pr.status = :status");
                params.put("status", f.status());
            }
            sql.append(")");
        }
    }

    private static String resolveSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return SORTS.get("newest");
        }
        String order = SORTS.get(sort.trim().toLowerCase(Locale.ROOT));
        if (order == null) {
            throw new IllegalArgumentException("Invalid 'sort'. Allowed values: " + SORT_OPTIONS + ".");
        }
        return order;
    }

    private static boolean notEmpty(List<?> list) {
        return list != null && !list.isEmpty();
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
