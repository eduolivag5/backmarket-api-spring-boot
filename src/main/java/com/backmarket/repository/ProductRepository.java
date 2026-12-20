package com.backmarket.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.backmarket.entity.Product;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID>, ProductRepositoryCustom {

    @Query("""
        SELECT p FROM Product p
        WHERE LOWER(p.nameShort) LIKE LOWER(CONCAT('%', :nameShort, '%'))
           OR LOWER(p.name)      LIKE LOWER(CONCAT('%', :name, '%'))
    """)
    Optional<Product> findByNameOrNameShort(@Param("name") String name, @Param("nameShort") String nameShort);

}
