package com.accenture.franquicias.core.usecase;

import com.accenture.franquicias.core.domain.Franquicia;
import com.accenture.franquicias.core.dto.CrearFranquiciaRequest;
import com.accenture.franquicias.core.dto.FranquiciaResponse;
import com.accenture.franquicias.core.dto.ProductoDestacadoResponse;
import com.accenture.franquicias.core.dto.RenombrarRequest;
import com.accenture.franquicias.core.exception.RecursoDuplicadoException;
import com.accenture.franquicias.core.exception.RecursoNoEncontradoException;
import com.accenture.franquicias.core.mapper.DominioMapper;
import com.accenture.franquicias.core.ports.in.FranquiciaServicePort;
import com.accenture.franquicias.core.ports.out.FranquiciaRepositoryPort;
import com.accenture.franquicias.core.ports.out.ProductoRepositoryPort;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Casos de uso del agregado {@code franquicia}. */
public class FranquiciaService implements FranquiciaServicePort {

    private final FranquiciaRepositoryPort franquiciaRepository;
    private final ProductoRepositoryPort productoRepository;

    public FranquiciaService(FranquiciaRepositoryPort franquiciaRepository,
                             ProductoRepositoryPort productoRepository) {
        this.franquiciaRepository = franquiciaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    public Mono<FranquiciaResponse> crear(CrearFranquiciaRequest request) {
        return Mono.fromCallable(() -> Franquicia.nueva(request.nombre()))
                .flatMap(franquicia -> exigirNombreLibre(franquicia.nombre()).thenReturn(franquicia))
                .flatMap(franquiciaRepository::guardar)
                .map(DominioMapper::aResponse);
    }

    @Override
    public Mono<FranquiciaResponse> renombrar(Long franquiciaId, RenombrarRequest request) {
        String nuevoNombre = request.nombre().trim();

        return exigirFranquicia(franquiciaId)
                .flatMap(franquicia -> franquicia.nombre().equals(nuevoNombre)
                        ? Mono.just(franquicia)
                        : exigirNombreLibre(nuevoNombre).thenReturn(franquicia))
                .map(franquicia -> franquicia.conNombre(nuevoNombre))
                .flatMap(franquiciaRepository::guardar)
                .map(DominioMapper::aResponse);
    }

    @Override
    public Flux<ProductoDestacadoResponse> productosConMayorStock(Long franquiciaId) {
        return exigirFranquicia(franquiciaId)
                .flatMapMany(franquicia -> productoRepository.buscarMayorStockPorFranquicia(franquicia.id()))
                .map(DominioMapper::aResponse);
    }

    /** Emite la franquicia o falla con 404 si no existe. */
    private Mono<Franquicia> exigirFranquicia(Long franquiciaId) {
        return franquiciaRepository.buscarPorId(franquiciaId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Franquicia", franquiciaId)));
    }

    /** Completa si el nombre está disponible; falla con 409 si ya está tomado. */
    private Mono<Void> exigirNombreLibre(String nombre) {
        return franquiciaRepository.existePorNombre(nombre)
                .filter(existe -> !existe)
                .switchIfEmpty(Mono.error(new RecursoDuplicadoException(
                        "Ya existe una franquicia con el nombre '%s'.".formatted(nombre))))
                .then();
    }
}