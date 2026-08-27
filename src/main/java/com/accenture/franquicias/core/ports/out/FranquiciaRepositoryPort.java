package com.accenture.franquicias.core.ports.out;

import com.accenture.franquicias.core.domain.Franquicia;

import reactor.core.publisher.Mono;

/**
 * Puerto de salida para la persistencia de franquicias.
 * Lo implementa un adaptador de infraestructura; el core solo conoce este contrato.
 */
public interface FranquiciaRepositoryPort {

    Mono<Franquicia> guardar(Franquicia franquicia);

    /** Vacío si no existe. */
    Mono<Franquicia> buscarPorId(Long id);

    Mono<Boolean> existePorNombre(String nombre);
}