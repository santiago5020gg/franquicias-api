package com.accenture.franquicias.core.exception;

/** Se lanza al violar una invariante del dominio. Mapea a HTTP 400. */
public class ReglaNegocioException extends DominioException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}