package it.unicam.cs.mpgc.jtime120007.service;

public class ProjectValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ProjectValidationException(String message) {
        super(message);
    }

    public ProjectValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
