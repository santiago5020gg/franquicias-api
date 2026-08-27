package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Representación de la tabla {@code sucursal}. */
@Table("sucursal")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SucursalEntity {

    @Id
    private Long id;

    private String nombre;

    /** Mapea a la columna {@code franquicia_id} por conversión camelCase → snake_case. */
    private Long franquiciaId;
}