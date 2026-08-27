package com.accenture.franquicias.core.ports.in;

import com.accenture.franquicias.core.dto.CrearSucursalRequest;
import com.accenture.franquicias.core.dto.RenombrarRequest;
import com.accenture.franquicias.core.dto.SucursalResponse;

import reactor.core.publisher.Mono;

/** Puerto de entrada del agregado {@code sucursal}. */
public interface SucursalServicePort {

    /** Criterio #3: agregar una nueva sucursal a una franquicia. */
    Mono<SucursalResponse> agregarAFranquicia(Long franquiciaId, CrearSucursalRequest request);

    /** Punto extra: actualizar el nombre de la sucursal. */
    Mono<SucursalResponse> renombrar(Long sucursalId, RenombrarRequest request);
}