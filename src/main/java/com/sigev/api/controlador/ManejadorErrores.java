package com.sigev.api.controlador;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.sigev.api.dto.ErrorRespuesta;

@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }
        ErrorRespuesta respuesta = new ErrorRespuesta(400, "Datos inválidos en la solicitud", errores);
        return ResponseEntity.badRequest().body(respuesta);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        ErrorRespuesta respuesta = new ErrorRespuesta(400, "Formato de datos inválido en la solicitud", Map.of());
        return ResponseEntity.badRequest().body(respuesta);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorRespuesta> manejarEstado(ResponseStatusException ex) {
        int codigo = ex.getStatusCode().value();
        String mensaje = ex.getReason() != null ? ex.getReason() : "Error en la solicitud";
        ErrorRespuesta respuesta = new ErrorRespuesta(codigo, mensaje, Map.of());
        return ResponseEntity.status(codigo).body(respuesta);
    }
}
