package com.accenture.franquicias.core.domain;

import com.accenture.franquicias.core.exception.ReglaNegocioException;

/** Reglas de validación de nombres, compartidas por las entidades del dominio. */
final class Nombres {

    private static final int LONGITUD_MAXIMA = 150;

    private Nombres() {
    }

    static String validar(String valor, String entidad) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("%s debe tener un nombre.".formatted(entidad));
        }
        String limpio = valor.trim();
        if (limpio.length() > LONGITUD_MAXIMA) {
            throw new ReglaNegocioException(
                    "%s no puede superar %d caracteres.".formatted(entidad, LONGITUD_MAXIMA));
        }
        return limpio;
    }
}