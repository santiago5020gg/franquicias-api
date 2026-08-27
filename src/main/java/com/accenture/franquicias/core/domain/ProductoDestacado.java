package com.accenture.franquicias.core.domain;

/**
 * Producto con mayor stock dentro de una sucursal.
 * Vista de solo lectura que resuelve el criterio de aceptación #7.
 */
public record ProductoDestacado(
        Long sucursalId,
        String sucursalNombre,
        Long productoId,
        String productoNombre,
        int stock) {
}