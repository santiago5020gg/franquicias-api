package com.accenture.franquicias.core.domain;

/**
 * Franquicia: agrupa un conjunto de sucursales.
 * Inmutable — cualquier cambio produce una instancia nueva.
 */
public record Franquicia(Long id, String nombre) {

    public Franquicia {
        nombre = Nombres.validar(nombre, "La franquicia");
    }

    /** Crea una franquicia aún no persistida (sin id). */
    public static Franquicia nueva(String nombre) {
        return new Franquicia(null, nombre);
    }

    /** Devuelve una copia con otro nombre. */
    public Franquicia conNombre(String nuevoNombre) {
        return new Franquicia(id, nuevoNombre);
    }
}