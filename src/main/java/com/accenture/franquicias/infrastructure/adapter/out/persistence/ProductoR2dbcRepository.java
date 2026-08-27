package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

/** Repositorio reactivo de productos. */
public interface ProductoR2dbcRepository extends ReactiveCrudRepository<ProductoEntity, Long> {

    Mono<Boolean> existsBySucursalIdAndNombre(Long sucursalId, String nombre);
}