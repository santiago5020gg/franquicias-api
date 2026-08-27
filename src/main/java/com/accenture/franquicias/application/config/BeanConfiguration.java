package com.accenture.franquicias.application.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.accenture.franquicias.core.ports.in.FranquiciaServicePort;
import com.accenture.franquicias.core.ports.in.ProductoServicePort;
import com.accenture.franquicias.core.ports.in.SucursalServicePort;
import com.accenture.franquicias.core.ports.out.FranquiciaRepositoryPort;
import com.accenture.franquicias.core.ports.out.ProductoRepositoryPort;
import com.accenture.franquicias.core.ports.out.SucursalRepositoryPort;
import com.accenture.franquicias.core.usecase.FranquiciaService;
import com.accenture.franquicias.core.usecase.ProductoService;
import com.accenture.franquicias.core.usecase.SucursalService;

/**
 * Registra los casos de uso como beans.
 * Mantiene el {@code core} libre de anotaciones de framework: es la capa de
 * aplicación la que decide cómo se ensambla el hexágono.
 */
@Configuration
public class BeanConfiguration {

    @Bean
    FranquiciaServicePort franquiciaServicePort(FranquiciaRepositoryPort franquiciaRepository,
                                                ProductoRepositoryPort productoRepository) {
        return new FranquiciaService(franquiciaRepository, productoRepository);
    }

    @Bean
    SucursalServicePort sucursalServicePort(SucursalRepositoryPort sucursalRepository,
                                            FranquiciaRepositoryPort franquiciaRepository) {
        return new SucursalService(sucursalRepository, franquiciaRepository);
    }

    @Bean
    ProductoServicePort productoServicePort(ProductoRepositoryPort productoRepository,
                                            SucursalRepositoryPort sucursalRepository) {
        return new ProductoService(productoRepository, sucursalRepository);
    }
}