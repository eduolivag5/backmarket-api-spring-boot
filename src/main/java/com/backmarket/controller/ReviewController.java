package com.backmarket.controller;

import com.backmarket.dto.ApiResponseDto;
import com.backmarket.dto.ReviewResponseDto;
import com.backmarket.service.ReviewService;
import com.backmarket.util.Pagination;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Tag(name="Reviews")
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /* GET */
    @Operation(
            summary = "Get reviews",
            description = "Retrieve product reviews, optionally filtered by product, stars and image."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request completed successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid filter value.",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @GetMapping
    public ResponseEntity<ApiResponseDto<List<ReviewResponseDto>>> getReviews(
            @Parameter(description = "Product id.")
            @RequestParam(required = false) UUID product,
            @Parameter(description = "Minimum stars (inclusive).")
            @RequestParam(required = false) Double minStars,
            @Parameter(description = "Maximum stars (inclusive).")
            @RequestParam(required = false) Double maxStars,
            @Parameter(description = "true: only reviews with image, false: only reviews without image.")
            @RequestParam(required = false) Boolean withImage,
            @Parameter(description = "Sort order: stars_desc, stars_asc. Default: stars_desc.")
            @RequestParam(required = false) String sort,
            @Parameter(description = "Maximum number of reviews returned (1-" + Pagination.MAX_LIMIT + ").")
            @RequestParam(required = false) Integer limit,
            @Parameter(description = "Page index (0-based), used together with limit.")
            @RequestParam(required = false) Integer page
    ) {
        if (minStars != null && maxStars != null && minStars > maxStars) {
            throw new IllegalArgumentException("'minStars' cannot be greater than 'maxStars'.");
        }

        return ResponseEntity.ok(
                new ApiResponseDto<>(false, "OK", reviewService.getReviews(
                        product, minStars, maxStars, withImage, sort, limit, page))
        );
    }
}
