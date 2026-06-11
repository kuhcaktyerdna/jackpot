package org.example.jackpot.exception;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(Class<?> clazz, Long id) {
        super(clazz.getSimpleName() + " with id " + id + " not found");
    }

    public EntityNotFoundException(String message) {
        super(message);
    }

}
