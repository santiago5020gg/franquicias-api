package com.accenture.franquicias.infrastructure.adapter.in;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.accenture.franquicias.core.dto.CrearSucursalRequest;
import com.accenture.franquicias.core.dto.RenombrarRequest;
import com.accenture.franquicias.core.dto.SucursalResponse;
import com.accenture.franquicias.core.ports.in.SucursalServicePort;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

/** Adaptador de entrada HTTP para el agregado {@code sucursal}. */
@RestController
@RequestMapping("/api/v1")
public class SucursalController {

    private final SucursalServicePort sucursalService;

    public SucursalController(SucursalServicePort sucursalService) {
        this.sucursalService = sucursalService;
    }

    /** Criterio #3: la sucursal se crea colgando de su franquicia. */
    @PostMapping("/franquicias/{franquiciaId}/sucursales")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SucursalResponse> agregar(@PathVariable Long franquiciaId,
                                          @Valid @RequestBody CrearSucursalRequest request) {
        return sucursalService.agregarAFranquicia(franquiciaId, request);
    }

    /** Punto extra: actualizar el nombre de la sucursal. */
    @PatchMapping("/sucursales/{sucursalId}/nombre")
    public Mono<SucursalResponse> renombrar(@PathVariable Long sucursalId,
                                            @Valid @RequestBody RenombrarRequest request) {
        return sucursalService.renombrar(sucursalId, request);
    }
}