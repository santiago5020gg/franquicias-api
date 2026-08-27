package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.accenture.franquicias.core.domain.Sucursal;
import com.accenture.franquicias.core.ports.out.SucursalRepositoryPort;

import reactor.core.publisher.Mono;

/** Adaptador R2DBC que satisface el puerto de salida de sucursales. */
@Component
public class SucursalPersistenceAdapter implements SucursalRepositoryPort {

    private final SucursalR2dbcRepository repository;

    public SucursalPersistenceAdapter(SucursalR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Sucursal> guardar(Sucursal sucursal) {
        return repository.save(PersistenceMapper.aEntidad(sucursal))
                .map(PersistenceMapper::aDominio);
    }

    @Override
    public Mono<Sucursal> buscarPorId(Long id) {
        return repository.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    public Mono<Boolean> existePorNombreEnFranquicia(Long franquiciaId, String nombre) {
        return repository.existsByFranquiciaIdAndNombre(franquiciaId, nombre);
    }
}