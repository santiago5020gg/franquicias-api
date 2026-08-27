package com.accenture.franquicias.core.domain;

/** Sucursal: pertenece a una franquicia y agrupa productos. */
public record Sucursal(Long id, String nombre, Long franquiciaId) {

    public Sucursal {
        nombre = Nombres.validar(nombre, "La sucursal");
    }

    public static Sucursal nueva(String nombre, Long franquiciaId) {
        return new Sucursal(null, nombre, franquiciaId);
    }

    public Sucursal conNombre(String nuevoNombre) {
        return new Sucursal(id, nuevoNombre, franquiciaId);
    }
}