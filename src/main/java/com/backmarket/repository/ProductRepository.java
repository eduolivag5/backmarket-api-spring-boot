package com.backmarket.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.backmarket.entity.Product;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID>, ProductRepositoryCustom {

    /*
     * Coincidencia EXACTA (sin distinguir mayúsculas). Antes era LIKE '%...%', con lo que
     * "Galaxy S24" encajaba también con "Galaxy S24 Ultra", "Galaxy S24+"... y fallaba con
     * "Query did not return a unique result". Devuelve una lista (el más antiguo primero)
     * para no romper si hay duplicados en la base de datos.
     */
    @Query("""
        SELECT p FROM Product p
        WHERE LOWER(p.nameShort) = LOWER(:nameShort)
           OR LOWER(p.name)      = LOWER(:name)
        ORDER BY p.createdAt ASC
    """)
    List<Product> findByNameOrNameShort(@Param("name") String name, @Param("nameShort") String nameShort);

}
