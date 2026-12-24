package com.backmarket.controller;

import com.backmarket.dto.PagedResult;
import com.backmarket.dto.ApiResponseDto;
import com.backmarket.dto.PriceResponseDto;
import com.backmarket.entity.Price;
import com.backmarket.service.PriceService;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@Tag(name="Prices")
@RequestMapping("/prices")
public class PriceController {

    @Autowired
    private PriceService priceService;

    /* GET */
    @Operation(
            summary = "Get prices",
            description = "Retrieve prices, optionally filtered by product, status and price range."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request completed successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid filter value.",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Product prices not found.",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @GetMapping
    public ResponseEntity<ApiResponseDto<?>> getPrices(
            @Parameter(description = "Product id.")
            @RequestParam(required = false) UUID id,
            @Parameter(description = "Phone status id.")
            @RequestParam(required = false) Integer status,
            @Parameter(description = "Minimum price (inclusive).")
            @RequestParam(required = false) Integer minPrice,
            @Parameter(description = "Maximum price (inclusive).")
            @RequestParam(required = false) Integer maxPrice,
            @Parameter(description = "Maximum number of prices returned (1-" + Pagination.MAX_LIMIT + ").")
            @RequestParam(required = false) Integer limit,
            @Parameter(description = "Page index (0-based), used together with limit.")
            @RequestParam(required = false) Integer page
    ) {
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("'minPrice' cannot be greater than 'maxPrice'.");
        }

        PagedResult<PriceResponseDto> prices =
                priceService.searchPrices(id, status, minPrice, maxPrice, limit, page);

        boolean onlyProductFilter = status == null && minPrice == null && maxPrice == null;
        if (id != null && onlyProductFilter && prices.total() == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new ApiResponseDto<>(true, "Product prices not found.", null)
            );
        }

        return ResponseEntity.ok(ApiResponseDto.ok(prices));
    }

    /* POST */
    @Operation(
            summary = "Create price",
            description = "Create a new price for a product and status combination."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Price created successfully."),
            @ApiResponse(responseCode = "409", description = "Price already exists.",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request body.",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<ApiResponseDto<?>> createPrice(
            @RequestBody(required = false) Price price
    ) {
        if (price != null && price.getProductId() != null && price.getStatus() != null) {
            // Antes se buscaba con price.getId() (siempre null en un alta), así que nunca detectaba duplicados
            Optional<Price> existing =
                    priceService.getPriceByProductAndStatus(price.getProductId(), price.getStatus());

            if (existing.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        new ApiResponseDto<>(true, "Price already exists.", null)
                );
            }

            return ResponseEntity.ok(
                    new ApiResponseDto<>(false, "OK", priceService.createPrice(price))
            );
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiResponseDto<>(true, "Bad request.", null)
        );
    }

    /* PUT */
    @Operation(
            summary = "Update price",
            description = "Update an existing product price, identified either by its 'id' or, "
                    + "when 'id' is omitted, by the 'productId' + 'status' combination."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Price updated successfully."),
            @ApiResponse(responseCode = "404", description = "Product price not found.",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request body.",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @PutMapping
    public ResponseEntity<ApiResponseDto<?>> updatePrice(
            @RequestBody(required = false) Price price
    ) {
        if (price != null) {
            // Sin id: se localiza el precio por producto + estado (el id del precio no se expone en la API)
            if (price.getId() == null) {
                if (price.getProductId() == null || price.getStatus() == null) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                            new ApiResponseDto<>(true, "Bad request: 'id' or 'productId' + 'status' are required.", null)
                    );
                }
                priceService.getPriceByProductAndStatus(price.getProductId(), price.getStatus())
                        .ifPresent(found -> price.setId(found.getId()));
            }

            Optional<PriceResponseDto> existing = price.getId() == null
                    ? Optional.empty()
                    : priceService.getPriceById(price.getId());

            if (existing.isPresent()) {
                return ResponseEntity.ok(
                        new ApiResponseDto<>(false, "OK",
                                priceService.updatePrice(price))
                );
            }

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new ApiResponseDto<>(true, "Product price not found.", null)
            );
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiResponseDto<>(true, "Bad request.", null)
        );
    }

    /* DELETE (bulk) */
    @Operation(
            summary = "Delete prices below an amount",
            description = "Delete every price strictly lower than 'price'. Returns the number of deleted prices."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Prices deleted successfully."),
            @ApiResponse(responseCode = "400", description = "Missing or invalid 'price' (must be > 0).",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @DeleteMapping("/below")
    public ResponseEntity<ApiResponseDto<?>> deletePricesBelow(
            @Parameter(description = "Prices strictly lower than this amount are deleted.", example = "50")
            @RequestParam Integer price
    ) {
        int deleted = priceService.deletePricesBelow(price);
        return ResponseEntity.ok(new ApiResponseDto<>(false, "OK", Map.of("deleted", deleted)));
    }

    /* DELETE */
    @Operation(
            summary = "Delete price",
            description = "Delete a product price by its 'id' or, when 'id' is omitted, "
                    + "by the 'productId' + 'status' combination."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Price deleted successfully."),
            @ApiResponse(responseCode = "404", description = "Product price not found.",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request parameter.",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @DeleteMapping
    public ResponseEntity<ApiResponseDto<?>> deletePrice(
            @Parameter(description = "Price id.")
            @RequestParam(required = false) UUID id,
            @Parameter(description = "Product id (used with 'status' when 'id' is omitted).")
            @RequestParam(required = false) UUID productId,
            @Parameter(description = "Phone status id (used with 'productId' when 'id' is omitted).")
            @RequestParam(required = false) Integer status
    ) {
        // Sin id: se localiza el precio por producto + estado (el id del precio no se expone en la API)
        if (id == null && productId != null && status != null) {
            Optional<Price> found = priceService.getPriceByProductAndStatus(productId, status);
            if (found.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        new ApiResponseDto<>(true, "Product price not found.", null)
                );
            }
            id = found.get().getId();
        }

        if (id != null) {
            Optional<PriceResponseDto> existing =
                    priceService.getPriceById(id);

            if (existing.isPresent()) {
                priceService.deletePrice(id);

                return ResponseEntity.ok(
                        new ApiResponseDto<>(false, "OK", null)
                );
            }

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new ApiResponseDto<>(true, "Product price not found.", null)
            );
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiResponseDto<>(true, "Bad request.", null)
        );
    }
}
