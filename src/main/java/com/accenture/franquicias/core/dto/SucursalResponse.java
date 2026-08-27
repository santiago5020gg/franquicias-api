package com.accenture.franquicias.core.dto;

/** Representación pública de una sucursal. */
public record SucursalResponse(Long id, String nombre, Long franquiciaId) {
}