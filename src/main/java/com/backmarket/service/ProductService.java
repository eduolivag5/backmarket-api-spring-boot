package com.backmarket.service;

import com.backmarket.dto.PagedResult;
import com.backmarket.dto.PriceResponseDto;
import com.backmarket.dto.ProductFilter;
import com.backmarket.dto.ProductResponseDto;
import com.backmarket.entity.Product;
import com.backmarket.repository.ProductRepository;
import com.backmarket.util.Pagination;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PriceService priceService;

    /* GET */
    public PagedResult<ProductResponseDto> searchProducts(ProductFilter filter) {
        Pagination.validate(filter.limit(), filter.page());
        if (filter.minPrice() != null && filter.maxPrice() != null
                && filter.minPrice() > filter.maxPrice()) {
            throw new IllegalArgumentException("'minPrice' cannot be greater than 'maxPrice'.");
        }

        return productRepository.search(filter).map(this::mapToProductResponse);
    }

    public Optional<ProductResponseDto> getProductById(UUID id) {
        return productRepository.findById(id)
                .map(this::mapToProductResponse);
    }

    public Optional<Product> getProductByNameOrNameShort(String name, String nameShort) {
        return productRepository.findByNameOrNameShort(name, nameShort).stream().findFirst();
    }

    private ProductResponseDto mapToProductResponse(Product product) {
        List<PriceResponseDto> prices =
                priceService.getPricesByProduct(product.getId());

        return new ProductResponseDto(
                product.getId(),
                product.getCreatedAt(),
                product.getCategory(),
                product.getBrand(),
                product.getNameShort(),
                product.getName(),
                product.getStorages(),
                product.getColors(),
                product.getImages(),
                product.getTags(),
                prices
        );
    }


    /* POST */
    public Product createProduct(Product product) {
        product.setId(null);
        return productRepository.save(product);
    }


    /* PUT */
    public Product updateProduct(Product product) {
        Product existingProduct =  productRepository.findById(product.getId()).get();
        existingProduct.setBrand(product.getBrand());
        existingProduct.setName(product.getName());
        existingProduct.setNameShort(product.getNameShort());
        existingProduct.setStorages(product.getStorages());
        existingProduct.setColors(product.getColors());
        existingProduct.setImages(product.getImages());
        existingProduct.setTags(product.getTags());
        return productRepository.save(existingProduct);
    }


    /* DELETE */
    public void deleteProduct(UUID id) {
        productRepository.deleteById(id);
    }
}
