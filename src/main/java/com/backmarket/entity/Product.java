package com.backmarket.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "products_v2")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID) // Hibernate 7 ya no permite persistir con id null
    @Column(columnDefinition = "uuid")
    private UUID id;

    // Lo rellena la base de datos (valor por defecto de la columna): no se envía en INSERT/UPDATE
    @Column(insertable = false, updatable = false)
    private String createdAt;
    private Integer category;
    private Integer brand;

    @Column(name = "name_short")
    @JsonAlias("name_short") // acepta también el nombre en snake_case (lo envía el scraper)
    private String nameShort;

    private String name;

    @Column(columnDefinition = "text[]")
    private String[] colors;

    @Column(columnDefinition = "integer[]")
    private Integer[] storages;

    @Column(columnDefinition = "text[]")
    private String[] images;

    @Column(columnDefinition = "text[]")
    private String[] tags;

}
