package io.urls.exception;

public class ResourceAlreadyReservedException extends RuntimeException {
    public ResourceAlreadyReservedException(String message) {
        super(message);
    }
}
