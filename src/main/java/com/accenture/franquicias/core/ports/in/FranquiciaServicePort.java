package com.accenture.franquicias.core.ports.in;

import com.accenture.franquicias.core.dto.CrearFranquiciaRequest;
import com.accenture.franquicias.core.dto.FranquiciaResponse;
import com.accenture.franquicias.core.dto.ProductoDestacadoResponse;
import com.accenture.franquicias.core.dto.RenombrarRequest;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Puerto de entrada del agregado {@code franquicia}.
 * Agrupa las operaciones de franquicia detrás de un solo contrato.
 */
public interface FranquiciaServicePort {

    /** Criterio #2: agregar una nueva franquicia. */
    Mono<FranquiciaResponse> crear(CrearFranquiciaRequest request);

    /** Punto extra: actualizar el nombre de la franquicia. */
    Mono<FranquiciaResponse> renombrar(Long franquiciaId, RenombrarRequest request);

    /** Criterio #7: producto con mayor stock por sucursal de una franquicia. */
    Flux<ProductoDestacadoResponse> productosConMayorStock(Long franquiciaId);
}