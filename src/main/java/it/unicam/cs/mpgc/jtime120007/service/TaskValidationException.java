package it.unicam.cs.mpgc.jtime120007.service;

public class TaskValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TaskValidationException(String message) {
        super(message);
    }

    public TaskValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
