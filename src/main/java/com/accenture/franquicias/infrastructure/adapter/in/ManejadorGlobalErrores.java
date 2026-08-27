package com.accenture.franquicias.infrastructure.adapter.in;

import java.time.Instant;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

import com.accenture.franquicias.core.exception.RecursoDuplicadoException;
import com.accenture.franquicias.core.exception.RecursoNoEncontradoException;
import com.accenture.franquicias.core.exception.ReglaNegocioException;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;

/** Traduce excepciones a respuestas HTTP con un formato uniforme. */
@RestControllerAdvice
public class ManejadorGlobalErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalErrores.class);

        /** Cuerpo JSON mal formado o parámetros ilegibles. */
    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorResponse> manejarEntradaInvalida(
            ServerWebInputException ex, ServerWebExchange exchange) {
        return construir(HttpStatus.BAD_REQUEST,
                "El cuerpo de la petición no es un JSON válido o le faltan campos.", exchange);
    }

    /** Cualquier otra excepción de Spring que ya trae un estado HTTP propio. */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> manejarEstadoHttp(
            ResponseStatusException ex, ServerWebExchange exchange) {
        HttpStatus estado = HttpStatus.valueOf(ex.getStatusCode().value());
        String mensaje = ex.getReason() != null ? ex.getReason() : estado.getReasonPhrase();
        return construir(estado, mensaje, exchange);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarNoEncontrado(
            RecursoNoEncontradoException ex, ServerWebExchange exchange) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), exchange);
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarDuplicado(
            RecursoDuplicadoException ex, ServerWebExchange exchange) {
        return construir(HttpStatus.CONFLICT, ex.getMessage(), exchange);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorResponse> manejarReglaNegocio(
            ReglaNegocioException ex, ServerWebExchange exchange) {
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), exchange);
    }

    /** Errores de {@code @Valid} sobre el cuerpo de la petición. */
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(
            WebExchangeBindException ex, ServerWebExchange exchange) {
        String detalle = ex.getFieldErrors().stream()
                .map(error -> "%s: %s".formatted(error.getField(), error.getDefaultMessage()))
                .collect(Collectors.joining("; "));
        return construir(HttpStatus.BAD_REQUEST, detalle, exchange);
    }

    /** Red de seguridad: restricciones de la base de datos ante condiciones de carrera. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarIntegridad(
            DataIntegrityViolationException ex, ServerWebExchange exchange) {
        log.warn("Violación de integridad en {}", exchange.getRequest().getPath(), ex);
        return construir(HttpStatus.CONFLICT,
                "La operación viola una restricción de integridad de los datos.", exchange);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarInesperado(
            Exception ex, ServerWebExchange exchange) {
        log.error("Error inesperado en {}", exchange.getRequest().getPath(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado.", exchange);
    }

    private ResponseEntity<ErrorResponse> construir(
            HttpStatus estado, String mensaje, ServerWebExchange exchange) {
        ErrorResponse cuerpo = new ErrorResponse(
                Instant.now(),
                estado.value(),
                estado.getReasonPhrase(),
                mensaje,
                exchange.getRequest().getPath().value());
        return ResponseEntity.status(estado).body(cuerpo);
    }
}