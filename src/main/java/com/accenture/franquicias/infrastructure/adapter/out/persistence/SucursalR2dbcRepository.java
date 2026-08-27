package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

/** Repositorio reactivo de sucursales. */
public interface SucursalR2dbcRepository extends ReactiveCrudRepository<SucursalEntity, Long> {

    Mono<Boolean> existsByFranquiciaIdAndNombre(Long franquiciaId, String nombre);
}