package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import com.accenture.franquicias.core.domain.Franquicia;
import com.accenture.franquicias.core.domain.Producto;
import com.accenture.franquicias.core.domain.Sucursal;

/** Traduce entre entidades de base de datos y modelos de dominio. */
final class PersistenceMapper {

    private PersistenceMapper() {
    }

    static Franquicia aDominio(FranquiciaEntity entidad) {
        return new Franquicia(entidad.getId(), entidad.getNombre());
    }

    static FranquiciaEntity aEntidad(Franquicia franquicia) {
        return new FranquiciaEntity(franquicia.id(), franquicia.nombre());
    }

    static Sucursal aDominio(SucursalEntity entidad) {
        return new Sucursal(entidad.getId(), entidad.getNombre(), entidad.getFranquiciaId());
    }

    static SucursalEntity aEntidad(Sucursal sucursal) {
        return new SucursalEntity(sucursal.id(), sucursal.nombre(), sucursal.franquiciaId());
    }

    static Producto aDominio(ProductoEntity entidad) {
        return new Producto(
                entidad.getId(), entidad.getNombre(), entidad.getStock(), entidad.getSucursalId());
    }

    static ProductoEntity aEntidad(Producto producto) {
        return new ProductoEntity(
                producto.id(), producto.nombre(), producto.stock(), producto.sucursalId());
    }
}