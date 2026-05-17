package com.sse.controller.errors;

public class EntityNotFoundException extends Exception {
    public EntityNotFoundException(String msg) {
        super(msg);
    }

    public EntityNotFoundException(String entity, String id) {
        super("%s not found for id %s".formatted(entity, id));
    }
}
