package com.mauricio.labreserve.shared.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super("%s con id %d no existe".formatted(resource, id));
    }
}
