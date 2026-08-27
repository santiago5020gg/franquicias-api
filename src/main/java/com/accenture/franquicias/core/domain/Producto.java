package com.accenture.franquicias.core.domain;

import com.accenture.franquicias.core.exception.ReglaNegocioException;

/** Producto ofertado en una sucursal, con su cantidad en stock. */
public record Producto(Long id, String nombre, int stock, Long sucursalId) {

    public Producto {
        nombre = Nombres.validar(nombre, "El producto");
        if (stock < 0) {
            throw new ReglaNegocioException("El stock no puede ser negativo.");
        }
    }

    public static Producto nuevo(String nombre, int stock, Long sucursalId) {
        return new Producto(null, nombre, stock, sucursalId);
    }

    public Producto conNombre(String nuevoNombre) {
        return new Producto(id, nuevoNombre, stock, sucursalId);
    }

    public Producto conStock(int nuevoStock) {
        return new Producto(id, nombre, nuevoStock, sucursalId);
    }
}