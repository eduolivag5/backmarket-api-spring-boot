package com.backmarket.service;

import com.backmarket.dto.PagedResult;
import com.backmarket.dto.ReviewResponseDto;
import com.backmarket.repository.ReviewRepository;
import com.backmarket.util.Pagination;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    public PagedResult<ReviewResponseDto> getReviews(UUID productId, Double minStars, Double maxStars,
                                              Boolean withImage, String sort,
                                              Integer limit, Integer page) {
        Sort order = switch (sort == null ? "stars_desc" : sort.trim().toLowerCase()) {
            case "stars_desc" -> Sort.by(Sort.Direction.DESC, "stars").and(Sort.by("id"));
            case "stars_asc" -> Sort.by(Sort.Direction.ASC, "stars").and(Sort.by("id"));
            default -> throw new IllegalArgumentException(
                    "Invalid 'sort'. Allowed values: stars_desc, stars_asc.");
        };

        Page<ReviewResponseDto> result = reviewRepository.search(productId, minStars, maxStars, withImage,
                Pagination.pageable(limit, page, order));
        return new PagedResult<>(result.getContent(), result.getTotalElements());
    }

}
