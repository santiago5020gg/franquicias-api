package com.accenture.franquicias.core.usecase;

import com.accenture.franquicias.core.domain.Producto;
import com.accenture.franquicias.core.dto.ActualizarStockRequest;
import com.accenture.franquicias.core.dto.CrearProductoRequest;
import com.accenture.franquicias.core.dto.ProductoResponse;
import com.accenture.franquicias.core.dto.RenombrarRequest;
import com.accenture.franquicias.core.exception.RecursoDuplicadoException;
import com.accenture.franquicias.core.exception.RecursoNoEncontradoException;
import com.accenture.franquicias.core.mapper.DominioMapper;
import com.accenture.franquicias.core.ports.in.ProductoServicePort;
import com.accenture.franquicias.core.ports.out.ProductoRepositoryPort;
import com.accenture.franquicias.core.ports.out.SucursalRepositoryPort;

import reactor.core.publisher.Mono;

/** Casos de uso del agregado {@code producto}. */
public class ProductoService implements ProductoServicePort {

    private final ProductoRepositoryPort productoRepository;
    private final SucursalRepositoryPort sucursalRepository;

    public ProductoService(ProductoRepositoryPort productoRepository,
                           SucursalRepositoryPort sucursalRepository) {
        this.productoRepository = productoRepository;
        this.sucursalRepository = sucursalRepository;
    }

    @Override
    public Mono<ProductoResponse> agregarASucursal(Long sucursalId, CrearProductoRequest request) {
        String nombre = request.nombre().trim();

        return sucursalRepository.buscarPorId(sucursalId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Sucursal", sucursalId)))
                .flatMap(sucursal -> exigirNombreLibre(sucursal.id(), nombre)
                        .then(Mono.fromCallable(
                                () -> Producto.nuevo(nombre, request.stock(), sucursal.id()))))
                .flatMap(productoRepository::guardar)
                .map(DominioMapper::aResponse);
    }

    @Override
    public Mono<Void> eliminar(Long productoId) {
        return exigirProducto(productoId)
                .flatMap(producto -> productoRepository.eliminarPorId(producto.id()));
    }

    @Override
    public Mono<ProductoResponse> actualizarStock(Long productoId, ActualizarStockRequest request) {
        return exigirProducto(productoId)
                .map(producto -> producto.conStock(request.stock()))
                .flatMap(productoRepository::guardar)
                .map(DominioMapper::aResponse);
    }

    @Override
    public Mono<ProductoResponse> renombrar(Long productoId, RenombrarRequest request) {
        String nuevoNombre = request.nombre().trim();

        return exigirProducto(productoId)
                .flatMap(producto -> producto.nombre().equals(nuevoNombre)
                        ? Mono.just(producto)
                        : exigirNombreLibre(producto.sucursalId(), nuevoNombre).thenReturn(producto))
                .map(producto -> producto.conNombre(nuevoNombre))
                .flatMap(productoRepository::guardar)
                .map(DominioMapper::aResponse);
    }

    private Mono<Producto> exigirProducto(Long productoId) {
        return productoRepository.buscarPorId(productoId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Producto", productoId)));
    }

    /** El nombre de producto debe ser único dentro de su sucursal. */
    private Mono<Void> exigirNombreLibre(Long sucursalId, String nombre) {
        return productoRepository.existePorNombreEnSucursal(sucursalId, nombre)
                .filter(existe -> !existe)
                .switchIfEmpty(Mono.error(new RecursoDuplicadoException(
                        "La sucursal %d ya tiene un producto llamado '%s'.".formatted(sucursalId, nombre))))
                .then();
    }
}