package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Representación de la tabla {@code franquicia}. Detalle de infraestructura. */
@Table("franquicia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FranquiciaEntity {

    @Id
    private Long id;

    private String nombre;
}