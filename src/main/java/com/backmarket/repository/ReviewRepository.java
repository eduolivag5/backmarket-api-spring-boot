package com.backmarket.repository;

import com.backmarket.dto.ReviewResponseDto;
import com.backmarket.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, Integer> {

    String SEARCH_FROM_WHERE = """
        FROM Review r
        JOIN r.product p
        JOIN r.user u
        WHERE (:productId IS NULL OR p.id = :productId)
          AND (:minStars  IS NULL OR r.stars >= :minStars)
          AND (:maxStars  IS NULL OR r.stars <= :maxStars)
          AND (:withImage IS NULL
               OR (:withImage = TRUE  AND r.image IS NOT NULL AND r.image <> '')
               OR (:withImage = FALSE AND (r.image IS NULL OR r.image = '')))
    """;

    @Query(value = """
        SELECT new com.backmarket.dto.ReviewResponseDto(
            r.id, r.stars, r.comment, r.image, p.id, p.nameShort, u.name
        )
    """ + SEARCH_FROM_WHERE,
           countQuery = "SELECT COUNT(r) " + SEARCH_FROM_WHERE)
    Page<ReviewResponseDto> search(@Param("productId") UUID productId,
                                   @Param("minStars") Double minStars,
                                   @Param("maxStars") Double maxStars,
                                   @Param("withImage") Boolean withImage,
                                   Pageable pageable);

}
