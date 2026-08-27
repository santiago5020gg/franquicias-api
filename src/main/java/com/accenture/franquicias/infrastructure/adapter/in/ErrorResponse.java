package com.accenture.franquicias.infrastructure.adapter.in;

import java.time.Instant;

/** Cuerpo uniforme de error para toda la API. */
public record ErrorResponse(
        Instant momento,
        int estado,
        String error,
        String mensaje,
        String ruta) {
}