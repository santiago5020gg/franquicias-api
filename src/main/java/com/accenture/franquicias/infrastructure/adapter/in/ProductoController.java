package com.accenture.franquicias.infrastructure.adapter.in;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.accenture.franquicias.core.dto.ActualizarStockRequest;
import com.accenture.franquicias.core.dto.CrearProductoRequest;
import com.accenture.franquicias.core.dto.ProductoResponse;
import com.accenture.franquicias.core.dto.RenombrarRequest;
import com.accenture.franquicias.core.ports.in.ProductoServicePort;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

/** Adaptador de entrada HTTP para el agregado {@code producto}. */
@RestController
@RequestMapping("/api/v1")
public class ProductoController {

    private final ProductoServicePort productoService;

    public ProductoController(ProductoServicePort productoService) {
        this.productoService = productoService;
    }

    /** Criterio #4. */
    @PostMapping("/sucursales/{sucursalId}/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ProductoResponse> agregar(@PathVariable Long sucursalId,
                                          @Valid @RequestBody CrearProductoRequest request) {
        return productoService.agregarASucursal(sucursalId, request);
    }

    /** Criterio #5. */
    @DeleteMapping("/productos/{productoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> eliminar(@PathVariable Long productoId) {
        return productoService.eliminar(productoId);
    }

    /** Criterio #6. */
    @PatchMapping("/productos/{productoId}/stock")
    public Mono<ProductoResponse> actualizarStock(@PathVariable Long productoId,
                                                  @Valid @RequestBody ActualizarStockRequest request) {
        return productoService.actualizarStock(productoId, request);
    }

    /** Punto extra: actualizar el nombre del producto. */
    @PatchMapping("/productos/{productoId}/nombre")
    public Mono<ProductoResponse> renombrar(@PathVariable Long productoId,
                                            @Valid @RequestBody RenombrarRequest request) {
        return productoService.renombrar(productoId, request);
    }
}