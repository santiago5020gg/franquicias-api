package com.accenture.franquicias.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo para crear una franquicia. */
public record CrearFranquiciaRequest(

        @NotBlank(message = "El nombre de la franquicia es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
        String nombre) {
}