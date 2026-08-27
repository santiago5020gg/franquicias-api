package com.accenture.franquicias.core.ports.in;

import com.accenture.franquicias.core.dto.ActualizarStockRequest;
import com.accenture.franquicias.core.dto.CrearProductoRequest;
import com.accenture.franquicias.core.dto.ProductoResponse;
import com.accenture.franquicias.core.dto.RenombrarRequest;

import reactor.core.publisher.Mono;

/** Puerto de entrada del agregado {@code producto}. */
public interface ProductoServicePort {

    /** Criterio #4: agregar un nuevo producto a una sucursal. */
    Mono<ProductoResponse> agregarASucursal(Long sucursalId, CrearProductoRequest request);

    /** Criterio #5: eliminar un producto de una sucursal. */
    Mono<Void> eliminar(Long productoId);

    /** Criterio #6: modificar el stock de un producto. */
    Mono<ProductoResponse> actualizarStock(Long productoId, ActualizarStockRequest request);

    /** Punto extra: actualizar el nombre del producto. */
    Mono<ProductoResponse> renombrar(Long productoId, RenombrarRequest request);
}