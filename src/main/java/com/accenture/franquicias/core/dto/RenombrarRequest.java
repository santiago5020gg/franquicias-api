package com.accenture.franquicias.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo para renombrar franquicia, sucursal o producto. */
public record RenombrarRequest(

        @NotBlank(message = "El nuevo nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
        String nombre) {
}