package com.backmarket.repository;

import com.backmarket.entity.Price;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PriceRepository extends JpaRepository<Price, UUID> {

    List<Price> findByProductId(UUID productId);

    Optional<Price> findByProductIdAndStatus (UUID productId, Integer status);

    /** Borra todos los precios estrictamente menores que 'price'. Devuelve cuántos se han borrado. */
    @Modifying
    @Transactional
    @Query("DELETE FROM Price p WHERE p.price < :price")
    int deleteByPriceLessThan(@Param("price") Integer price);

    String SEARCH_WHERE = """
        WHERE (:productId IS NULL OR p.productId = :productId)
          AND (:status    IS NULL OR p.status    = :status)
          AND (:minPrice  IS NULL OR p.price    >= :minPrice)
          AND (:maxPrice  IS NULL OR p.price    <= :maxPrice)
    """;

    @Query(value = "SELECT p FROM Price p " + SEARCH_WHERE,
           countQuery = "SELECT COUNT(p) FROM Price p " + SEARCH_WHERE)
    Page<Price> search(@Param("productId") UUID productId,
                       @Param("status") Integer status,
                       @Param("minPrice") Integer minPrice,
                       @Param("maxPrice") Integer maxPrice,
                       Pageable pageable);

}
