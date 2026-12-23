package com.backmarket.dto;

import java.util.List;
import java.util.function.Function;

/**
 * A page of results plus the total number of records matching the filters (ignoring limit/page).
 */
public record PagedResult<T>(List<T> items, long total) {

    public <R> PagedResult<R> map(Function<? super T, ? extends R> mapper) {
        return new PagedResult<>(items.stream().<R>map(mapper).toList(), total);
    }
}
