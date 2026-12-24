package com.backmarket.controller;

import com.backmarket.dto.ApiResponseDto;
import com.backmarket.dto.ProductFilter;
import com.backmarket.dto.ProductResponseDto;
import com.backmarket.entity.Product;
import com.backmarket.repository.ProductRepositoryImpl;
import com.backmarket.service.ProductService;
import com.backmarket.util.Pagination;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@Tag(name="Products")
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    /* GET */
    @Operation(
            summary = "Get products",
            description = "Retrieve a product by id, or search products combining any of the optional filters. "
                    + "List filters accept comma separated values (e.g. category=1,2) and match ANY of them."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request completed successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid filter value.",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Product not found.",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @GetMapping
    public ResponseEntity<ApiResponseDto<?>> getProducts(
            @Parameter(description = "Product id. If present, the other filters are ignored.")
            @RequestParam(required = false) UUID id,
            @Parameter(description = "Free text searched in name and short name (all words must match).")
            @RequestParam(required = false) String search,
            @Parameter(description = "Category ids, comma separated.", example = "1,2")
            @RequestParam(required = false) String category,
            @Parameter(description = "Brand ids, comma separated.", example = "3")
            @RequestParam(required = false) String brand,
            @Parameter(description = "Tags, comma separated.")
            @RequestParam(required = false) String tags,
            @Parameter(description = "Colors, comma separated.")
            @RequestParam(required = false) String colors,
            @Parameter(description = "Storage sizes, comma separated.", example = "128,256")
            @RequestParam(required = false) String storage,
            @Parameter(description = "Minimum price (at least one price of the product must be >= this).")
            @RequestParam(required = false) Integer minPrice,
            @Parameter(description = "Maximum price (at least one price of the product must be <= this).")
            @RequestParam(required = false) Integer maxPrice,
            @Parameter(description = "Phone status id the product must have a price for "
                    + "(combined with minPrice/maxPrice on that same price).")
            @RequestParam(required = false) Integer status,
            @Parameter(description = "Sort order: " + ProductRepositoryImpl.SORT_OPTIONS + ". Default: newest.")
            @RequestParam(required = false) String sort,
            @Parameter(description = "Maximum number of products returned (1-" + Pagination.MAX_LIMIT + ").")
            @RequestParam(required = false) Integer limit,
            @Parameter(description = "Page index (0-based), used together with limit.")
            @RequestParam(required = false) Integer page
    ) {
        if (id != null) {
            Optional<ProductResponseDto> product = productService.getProductById(id);
            if (product.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        new ApiResponseDto<>(true, "Product not found.", null)
                );
            }
            return ResponseEntity.ok(new ApiResponseDto<>(false, "OK", product.get()));
        }

        ProductFilter filter = new ProductFilter(
                search,
                Pagination.csvInts(category, "category"),
                Pagination.csvInts(brand, "brand"),
                Pagination.csv(tags),
                Pagination.csv(colors),
                Pagination.csvInts(storage, "storage"),
                minPrice, maxPrice, status, sort, limit, page
        );

        return ResponseEntity.ok(ApiResponseDto.ok(productService.searchProducts(filter)));
    }

    /* POST */
    @Operation(
            summary = "Create product",
            description = "Create a new product if it does not already exist."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Product created successfully."),
            @ApiResponse(responseCode = "409", description = "Product already exists. "
                    + "'data.id' contains the id of the existing product."),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<ApiResponseDto<?>> createProduct(
            @RequestBody Product product
    ) {
        Optional<Product> existing = productService.getProductByNameOrNameShort(
                product.getName(),
                product.getNameShort()
        );

        if (existing.isPresent()) {
            // Devolvemos el id del producto existente para que el cliente pueda actualizarlo
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    new ApiResponseDto<>(true, "Product already exists.",
                            Map.of("id", existing.get().getId()))
            );
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponseDto<>(false, "OK", productService.createProduct(product))
        );
    }

    /* PUT */
    @Operation(
            summary = "Update product",
            description = "Update an existing product by its ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product updated successfully."),
            @ApiResponse(responseCode = "404", description = "Product not found.",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @PutMapping
    public ResponseEntity<ApiResponseDto<?>> updateProduct(
            @RequestBody Product product
    ) {
        Optional<ProductResponseDto> existing =
                productService.getProductById(product.getId());

        if (existing.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    new ApiResponseDto<>(true, "Product does not exist.", null)
            );
        }

        return ResponseEntity.ok(
                new ApiResponseDto<>(false, "OK", productService.updateProduct(product))
        );
    }

    /* DELETE */
    @Operation(
            summary = "Delete product",
            description = "Delete a product by its ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product deleted successfully."),
            @ApiResponse(responseCode = "404", description = "Product not found.",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @DeleteMapping
    public ResponseEntity<ApiResponseDto<?>> deleteProduct(
            @RequestParam UUID id
    ) {
        Optional<ProductResponseDto> existing = productService.getProductById(id);

        if (existing.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    new ApiResponseDto<>(true, "Product does not exist.", null)
            );
        }

        productService.deleteProduct(id);

        return ResponseEntity.ok(
                new ApiResponseDto<>(false, "OK", null)
        );
    }
}
