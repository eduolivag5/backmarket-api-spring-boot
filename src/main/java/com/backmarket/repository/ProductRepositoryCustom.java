package com.backmarket.repository;

import com.backmarket.dto.PagedResult;
import com.backmarket.dto.ProductFilter;
import com.backmarket.entity.Product;

public interface ProductRepositoryCustom {

    /** Returns the requested page plus the total number of products matching the filter. */
    PagedResult<Product> search(ProductFilter filter);

}
