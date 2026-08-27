package com.accenture.franquicias.core.ports.out;

import com.accenture.franquicias.core.domain.Producto;
import com.accenture.franquicias.core.domain.ProductoDestacado;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Puerto de salida para la persistencia de productos. */
public interface ProductoRepositoryPort {

    Mono<Producto> guardar(Producto producto);

    Mono<Producto> buscarPorId(Long id);

    /** Valida la unicidad del nombre dentro de una misma sucursal. */
    Mono<Boolean> existePorNombreEnSucursal(Long sucursalId, String nombre);

    Mono<Void> eliminarPorId(Long id);

    /**
     * Resuelve el criterio de aceptación #7: por cada sucursal de la franquicia,
     * el producto con mayor stock. Una sola consulta, sin N+1.
     */
    Flux<ProductoDestacado> buscarMayorStockPorFranquicia(Long franquiciaId);
}