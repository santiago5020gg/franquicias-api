package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Representación de la tabla {@code producto}. */
@Table("producto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoEntity {

    @Id
    private Long id;

    private String nombre;

    private int stock;

    /** Mapea a la columna {@code sucursal_id}. */
    private Long sucursalId;
}