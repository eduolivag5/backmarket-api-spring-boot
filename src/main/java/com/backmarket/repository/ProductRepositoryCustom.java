package com.backmarket.repository;

import com.backmarket.dto.ProductFilter;
import com.backmarket.entity.Product;

import java.util.List;

public interface ProductRepositoryCustom {

    List<Product> search(ProductFilter filter);

}
