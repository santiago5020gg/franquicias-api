package com.accenture.franquicias.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo para agregar una sucursal a una franquicia. */
public record CrearSucursalRequest(

        @NotBlank(message = "El nombre de la sucursal es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
        String nombre) {
}