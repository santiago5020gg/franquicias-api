package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.accenture.franquicias.core.domain.Franquicia;
import com.accenture.franquicias.core.ports.out.FranquiciaRepositoryPort;

import reactor.core.publisher.Mono;

/** Adaptador R2DBC que satisface el puerto de salida de franquicias. */
@Component
public class FranquiciaPersistenceAdapter implements FranquiciaRepositoryPort {

    private final FranquiciaR2dbcRepository repository;

    public FranquiciaPersistenceAdapter(FranquiciaR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Franquicia> guardar(Franquicia franquicia) {
        return repository.save(PersistenceMapper.aEntidad(franquicia))
                .map(PersistenceMapper::aDominio);
    }

    @Override
    public Mono<Franquicia> buscarPorId(Long id) {
        return repository.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    public Mono<Boolean> existePorNombre(String nombre) {
        return repository.existsByNombre(nombre);
    }
}