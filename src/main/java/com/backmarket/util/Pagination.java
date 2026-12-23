package com.backmarket.util;

import com.backmarket.dto.PagedResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Arrays;
import java.util.List;

/**
 * Helpers for the "limit" / "page" query parameters shared by all GET endpoints.
 * <ul>
 *     <li>limit: maximum number of items returned (null = no limit).</li>
 *     <li>page: 0-based page index, only meaningful together with limit (default 0).</li>
 * </ul>
 */
public final class Pagination {

    public static final int MAX_LIMIT = 500;

    private Pagination() {}

    public static void validate(Integer limit, Integer page) {
        if (limit != null && (limit < 1 || limit > MAX_LIMIT)) {
            throw new IllegalArgumentException("'limit' must be between 1 and " + MAX_LIMIT + ".");
        }
        if (page != null && page < 0) {
            throw new IllegalArgumentException("'page' must be greater than or equal to 0.");
        }
    }

    public static int offset(Integer limit, Integer page) {
        if (limit == null || page == null) {
            return 0;
        }
        return limit * page;
    }

    public static Pageable pageable(Integer limit, Integer page, Sort sort) {
        validate(limit, page);
        if (limit == null) {
            return Pageable.unpaged(sort);
        }
        return PageRequest.of(page == null ? 0 : page, limit, sort);
    }

    /** Applies limit/page to an in-memory list (used for small lookup tables). */
    public static <T> PagedResult<T> apply(List<T> items, Integer limit, Integer page) {
        validate(limit, page);
        if (limit == null) {
            return new PagedResult<>(items, items.size());
        }
        int from = Math.min(offset(limit, page), items.size());
        int to = Math.min(from + limit, items.size());
        return new PagedResult<>(items.subList(from, to), items.size());
    }

    /** Splits a comma separated query param ("a, b,c") into trimmed, non-empty values. */
    public static List<String> csv(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public static List<Integer> csvInts(String value, String paramName) {
        try {
            return csv(value).stream().map(Integer::parseInt).toList();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + paramName + "' must be a comma separated list of integers.");
        }
    }
}
