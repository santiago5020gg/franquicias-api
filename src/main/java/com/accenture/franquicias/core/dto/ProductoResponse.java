package com.accenture.franquicias.core.dto;

/** Representación pública de un producto. */
public record ProductoResponse(Long id, String nombre, int stock, Long sucursalId) {
}