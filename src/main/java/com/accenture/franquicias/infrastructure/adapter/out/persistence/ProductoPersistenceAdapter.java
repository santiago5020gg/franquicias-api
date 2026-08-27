package com.accenture.franquicias.infrastructure.adapter.out.persistence;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;

import com.accenture.franquicias.core.domain.Producto;
import com.accenture.franquicias.core.domain.ProductoDestacado;
import com.accenture.franquicias.core.ports.out.ProductoRepositoryPort;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Adaptador R2DBC que satisface el puerto de salida de productos. */
@Component
public class ProductoPersistenceAdapter implements ProductoRepositoryPort {

    /**
     * Criterio #7: por cada sucursal de la franquicia, el producto con mayor stock.
     * {@code DISTINCT ON} es propio de PostgreSQL: con el {@code ORDER BY} de abajo,
     * conserva la primera fila de cada sucursal, que es la de mayor stock.
     * El desempate por {@code p.id ASC} vuelve el resultado determinista.
     */
    private static final String SQL_MAYOR_STOCK_POR_SUCURSAL = """
            SELECT DISTINCT ON (s.id)
                   s.id     AS sucursal_id,
                   s.nombre AS sucursal_nombre,
                   p.id     AS producto_id,
                   p.nombre AS producto_nombre,
                   p.stock  AS stock
              FROM sucursal s
              JOIN producto p ON p.sucursal_id = s.id
             WHERE s.franquicia_id = :franquiciaId
             ORDER BY s.id, p.stock DESC, p.id ASC
            """;

    private final ProductoR2dbcRepository repository;
    private final DatabaseClient databaseClient;

    public ProductoPersistenceAdapter(ProductoR2dbcRepository repository,
                                      DatabaseClient databaseClient) {
        this.repository = repository;
        this.databaseClient = databaseClient;
    }

    @Override
    public Mono<Producto> guardar(Producto producto) {
        return repository.save(PersistenceMapper.aEntidad(producto))
                .map(PersistenceMapper::aDominio);
    }

    @Override
    public Mono<Producto> buscarPorId(Long id) {
        return repository.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    public Mono<Boolean> existePorNombreEnSucursal(Long sucursalId, String nombre) {
        return repository.existsBySucursalIdAndNombre(sucursalId, nombre);
    }

    @Override
    public Mono<Void> eliminarPorId(Long id) {
        return repository.deleteById(id);
    }

    @Override
    public Flux<ProductoDestacado> buscarMayorStockPorFranquicia(Long franquiciaId) {
        return databaseClient.sql(SQL_MAYOR_STOCK_POR_SUCURSAL)
                .bind("franquiciaId", franquiciaId)
                .map((row, metadata) -> new ProductoDestacado(
                        row.get("sucursal_id", Long.class),
                        row.get("sucursal_nombre", String.class),
                        row.get("producto_id", Long.class),
                        row.get("producto_nombre", String.class),
                        row.get("stock", Integer.class)))
                .all();
    }
}