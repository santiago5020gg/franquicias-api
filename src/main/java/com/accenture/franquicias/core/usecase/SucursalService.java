package com.accenture.franquicias.core.usecase;

import com.accenture.franquicias.core.domain.Sucursal;
import com.accenture.franquicias.core.dto.CrearSucursalRequest;
import com.accenture.franquicias.core.dto.RenombrarRequest;
import com.accenture.franquicias.core.dto.SucursalResponse;
import com.accenture.franquicias.core.exception.RecursoDuplicadoException;
import com.accenture.franquicias.core.exception.RecursoNoEncontradoException;
import com.accenture.franquicias.core.mapper.DominioMapper;
import com.accenture.franquicias.core.ports.in.SucursalServicePort;
import com.accenture.franquicias.core.ports.out.FranquiciaRepositoryPort;
import com.accenture.franquicias.core.ports.out.SucursalRepositoryPort;

import reactor.core.publisher.Mono;

/** Casos de uso del agregado {@code sucursal}. */
public class SucursalService implements SucursalServicePort {

    private final SucursalRepositoryPort sucursalRepository;
    private final FranquiciaRepositoryPort franquiciaRepository;

    public SucursalService(SucursalRepositoryPort sucursalRepository,
                           FranquiciaRepositoryPort franquiciaRepository) {
        this.sucursalRepository = sucursalRepository;
        this.franquiciaRepository = franquiciaRepository;
    }

    @Override
    public Mono<SucursalResponse> agregarAFranquicia(Long franquiciaId, CrearSucursalRequest request) {
        String nombre = request.nombre().trim();

        return franquiciaRepository.buscarPorId(franquiciaId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Franquicia", franquiciaId)))
                .flatMap(franquicia -> exigirNombreLibre(franquicia.id(), nombre)
                        .then(Mono.fromCallable(() -> Sucursal.nueva(nombre, franquicia.id()))))
                .flatMap(sucursalRepository::guardar)
                .map(DominioMapper::aResponse);
    }

    @Override
    public Mono<SucursalResponse> renombrar(Long sucursalId, RenombrarRequest request) {
        String nuevoNombre = request.nombre().trim();

        return sucursalRepository.buscarPorId(sucursalId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Sucursal", sucursalId)))
                .flatMap(sucursal -> sucursal.nombre().equals(nuevoNombre)
                        ? Mono.just(sucursal)
                        : exigirNombreLibre(sucursal.franquiciaId(), nuevoNombre).thenReturn(sucursal))
                .map(sucursal -> sucursal.conNombre(nuevoNombre))
                .flatMap(sucursalRepository::guardar)
                .map(DominioMapper::aResponse);
    }

    /** El nombre de sucursal debe ser único dentro de su franquicia. */
    private Mono<Void> exigirNombreLibre(Long franquiciaId, String nombre) {
        return sucursalRepository.existePorNombreEnFranquicia(franquiciaId, nombre)
                .filter(existe -> !existe)
                .switchIfEmpty(Mono.error(new RecursoDuplicadoException(
                        "La franquicia %d ya tiene una sucursal llamada '%s'.".formatted(franquiciaId, nombre))))
                .then();
    }
}