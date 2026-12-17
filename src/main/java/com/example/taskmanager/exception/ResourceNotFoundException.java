package com.example.taskmanager.exception;

/** Unchecked exception: no need to declare "throws" everywhere; the global handler maps it to 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
