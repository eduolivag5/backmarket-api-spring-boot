package com.backmarket.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name="prices_v2")
public class Price {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID) // Hibernate 7 ya no permite persistir con id null
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "id_product", columnDefinition = "uuid")
    @JsonAlias("id_product") // acepta también el nombre en snake_case (lo envía el scraper)
    private UUID productId;

    private Integer status;
    private Integer price;

}
