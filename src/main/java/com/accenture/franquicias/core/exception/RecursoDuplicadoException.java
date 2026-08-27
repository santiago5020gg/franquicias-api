package com.accenture.franquicias.core.exception;

/** Se lanza al intentar crear algo que ya existe. Mapea a HTTP 409. */
public class RecursoDuplicadoException extends DominioException {

    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}