package com.backmarket.controller;

import com.backmarket.dto.ApiResponseDto;
import com.backmarket.entity.Category;
import com.backmarket.service.CategoryService;
import com.backmarket.util.Pagination;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@Tag(name="Categories")
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /* GET */
    @Operation(
            summary = "Get categories",
            description = "Retrieve a single category by its ID, or all categories optionally filtered by name."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request completed successfully."),
            @ApiResponse(responseCode = "404", description = "Category not found.",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error.",
                    content = @Content)
    })
    @GetMapping
    public ResponseEntity<ApiResponseDto<?>> getCategories(
            @Parameter(description = "Category id. If present, the other filters are ignored.")
            @RequestParam(required = false) Integer id,
            @Parameter(description = "Text contained in the category name (case insensitive).")
            @RequestParam(required = false) String search,
            @Parameter(description = "Maximum number of categories returned (1-" + Pagination.MAX_LIMIT + ").")
            @RequestParam(required = false) Integer limit,
            @Parameter(description = "Page index (0-based), used together with limit.")
            @RequestParam(required = false) Integer page
    ) {
        if (id != null) {
            Optional<Category> category = categoryService.getCategoryById(id);

            return category.<ResponseEntity<ApiResponseDto<?>>>map(value ->
                    ResponseEntity.ok(
                            new ApiResponseDto<>(false, "OK", Map.of(
                                    "id", value.getId(),
                                    "name", value.getCategory()
                            ))
                    )
            ).orElseGet(() ->
                    ResponseEntity.status(404).body(
                            new ApiResponseDto<>(true, "Category not found.", null)
                    )
            );
        }

        List<Category> categories = categoryService.getCategories(search, limit, page);
        List<Map<String, Object>> data = new ArrayList<>();

        for (Category c : categories) {
            data.add(Map.of(
                    "id", c.getId(),
                    "name", c.getCategory()
            ));
        }

        return ResponseEntity.ok(
                new ApiResponseDto<>(false, "OK", data)
        );
    }
}
