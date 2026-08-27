package com.accenture.franquicias.core.exception;

/** Se lanza cuando se referencia un id que no existe. Mapea a HTTP 404. */
public class RecursoNoEncontradoException extends DominioException {

    public RecursoNoEncontradoException(String recurso, Long id) {
        super("%s con id %d no existe.".formatted(recurso, id));
    }
}