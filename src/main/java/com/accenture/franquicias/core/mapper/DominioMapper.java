package com.accenture.franquicias.core.mapper;

import com.accenture.franquicias.core.domain.Franquicia;
import com.accenture.franquicias.core.domain.Producto;
import com.accenture.franquicias.core.domain.ProductoDestacado;
import com.accenture.franquicias.core.domain.Sucursal;
import com.accenture.franquicias.core.dto.FranquiciaResponse;
import com.accenture.franquicias.core.dto.ProductoDestacadoResponse;
import com.accenture.franquicias.core.dto.ProductoResponse;
import com.accenture.franquicias.core.dto.SucursalResponse;

/** Traduce modelos de dominio a las representaciones públicas de la API. */
public final class DominioMapper {

    private DominioMapper() {
    }

    public static FranquiciaResponse aResponse(Franquicia franquicia) {
        return new FranquiciaResponse(franquicia.id(), franquicia.nombre());
    }

    public static SucursalResponse aResponse(Sucursal sucursal) {
        return new SucursalResponse(sucursal.id(), sucursal.nombre(), sucursal.franquiciaId());
    }

    public static ProductoResponse aResponse(Producto producto) {
        return new ProductoResponse(
                producto.id(), producto.nombre(), producto.stock(), producto.sucursalId());
    }

    public static ProductoDestacadoResponse aResponse(ProductoDestacado destacado) {
        return new ProductoDestacadoResponse(
                destacado.sucursalId(),
                destacado.sucursalNombre(),
                destacado.productoId(),
                destacado.productoNombre(),
                destacado.stock());
    }
}