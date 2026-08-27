package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

/** Repositorio reactivo de franquicias. */
public interface FranquiciaR2dbcRepository extends ReactiveCrudRepository<FranquiciaEntity, Long> {

    Mono<Boolean> existsByNombre(String nombre);
}