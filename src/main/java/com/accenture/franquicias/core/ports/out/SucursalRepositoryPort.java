package com.accenture.franquicias.core.ports.out;

import com.accenture.franquicias.core.domain.Sucursal;

import reactor.core.publisher.Mono;

/** Puerto de salida para la persistencia de sucursales. */
public interface SucursalRepositoryPort {

    Mono<Sucursal> guardar(Sucursal sucursal);

    Mono<Sucursal> buscarPorId(Long id);

    /** Valida la unicidad del nombre dentro de una misma franquicia. */
    Mono<Boolean> existePorNombreEnFranquicia(Long franquiciaId, String nombre);
}