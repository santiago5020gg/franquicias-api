package com.accenture.franquicias.infrastructure.adapter.in;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.accenture.franquicias.core.dto.CrearFranquiciaRequest;
import com.accenture.franquicias.core.dto.FranquiciaResponse;
import com.accenture.franquicias.core.dto.ProductoDestacadoResponse;
import com.accenture.franquicias.core.dto.RenombrarRequest;
import com.accenture.franquicias.core.ports.in.FranquiciaServicePort;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Adaptador de entrada HTTP para el agregado {@code franquicia}. */
@RestController
@RequestMapping("/api/v1/franquicias")
public class FranquiciaController {

    private final FranquiciaServicePort franquiciaService;

    public FranquiciaController(FranquiciaServicePort franquiciaService) {
        this.franquiciaService = franquiciaService;
    }

    /** Criterio #2. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranquiciaResponse> crear(@Valid @RequestBody CrearFranquiciaRequest request) {
        return franquiciaService.crear(request);
    }

    /** Punto extra: actualizar el nombre de la franquicia. */
    @PatchMapping("/{franquiciaId}/nombre")
    public Mono<FranquiciaResponse> renombrar(@PathVariable Long franquiciaId,
                                              @Valid @RequestBody RenombrarRequest request) {
        return franquiciaService.renombrar(franquiciaId, request);
    }

    /** Criterio #7. */
    @GetMapping("/{franquiciaId}/productos-mayor-stock")
    public Flux<ProductoDestacadoResponse> productosConMayorStock(@PathVariable Long franquiciaId) {
        return franquiciaService.productosConMayorStock(franquiciaId);
    }
}