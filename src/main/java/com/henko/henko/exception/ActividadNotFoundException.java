package com.henko.henko.exception;

public class ActividadNotFoundException extends RuntimeException {

    public ActividadNotFoundException(Integer id) {
        super("No se encontró la actividad con ID: " + id);
    }

    public ActividadNotFoundException(String message) {
        super(message);
    }
}
