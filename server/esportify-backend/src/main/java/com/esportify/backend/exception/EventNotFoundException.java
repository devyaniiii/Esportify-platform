package com.esportify.backend.exception;

public class EventNotFoundException extends RuntimeException {
    public EventNotFoundException(String resource, Long id) {
        super(resource + " not found with id " + id);
    }
}
