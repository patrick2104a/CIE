package com.api.cie.shared.exception;

import java.util.List;

import org.apache.tomcat.util.http.InvalidParameterException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.api.cie.shared.response.ResponseBase;

import lombok.extern.slf4j.Slf4j;

@ControllerAdvice 
@Slf4j
public class GlobalExceptionHandler {

     @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseBase<Object>> handleGenericException(Exception ex) {
        // antes se devolvía el 500 sin dejar rastro en el log — cualquier error no controlado
        // en toda la app quedaba invisible en consola, imposible de diagnosticar sin esto
        log.error("Error no controlado", ex);

        ResponseBase<Object> response = ResponseBase.error("Error interno del servidor");

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

   
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseBase<Object>> handleValidation(MethodArgumentNotValidException ex) {

        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .toList();

        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error(errors));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ResponseBase<Object>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ResponseBase.error(ex.getMessage()));
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ResponseBase<Object>> handleInvalidSort(PropertyReferenceException ex) {
        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error("Campo de ordenamiento no válido: " + ex.getPropertyName()));
    }

    // Texto mal codificado en la URL (Tomcat) o con caracteres que PostgreSQL no admite, como el nulo.
    // La API es de solo lectura: un error de datos siempre viene de lo que envió el cliente.
    @ExceptionHandler({ InvalidParameterException.class, DataIntegrityViolationException.class })
    public ResponseEntity<ResponseBase<Object>> handleInvalidText(Exception ex) {
        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error("La petición contiene caracteres no válidos"));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ResponseBase<Object>> handleNoResource(NoResourceFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ResponseBase.error("Ruta no encontrada"));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ResponseBase<Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(ex.getHeaders())
                .body(ResponseBase.error("Método HTTP no permitido"));
    }
    
}
