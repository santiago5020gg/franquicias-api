package com.accenture.franquicias.core.dto;

/**
 * Producto con mayor stock de una sucursal, indicando a qué sucursal pertenece.
 * Responde al criterio de aceptación #7.
 */
public record ProductoDestacadoResponse(
        Long sucursalId,
        String sucursalNombre,
        Long productoId,
        String productoNombre,
        int stock) {
}