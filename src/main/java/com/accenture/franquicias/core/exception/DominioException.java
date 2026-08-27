package com.accenture.franquicias.core.exception;

/**
 * Raíz de todas las excepciones de negocio.
 * Permite que el manejador global las capture de forma genérica.
 */
public abstract class DominioException extends RuntimeException {

    protected DominioException(String mensaje) {
        super(mensaje);
    }
}