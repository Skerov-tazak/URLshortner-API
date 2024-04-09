package io.urls.exception;

import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

//This class extends ResponseEntityExceptionHandler, and provides custom exception handling.
//To add a custom exception handling, you can either override method from the parent class,
//or create new exception class, that extends runtime exception, and add method with proper annotation.
//Responses should be encapsulated with class ApiError, which creates timestamp, and displays proper messages.
@ControllerAdvice
@RestController
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    //Case when link is not found in a database.
    @ExceptionHandler(ResourceNotFoundException.class)
    protected ResponseEntity<Object> handleResourceNotFoundException(
            ResourceNotFoundException ex) {
        ApiError apiError = new ApiError(HttpStatusCode.valueOf(404), ex.getLocalizedMessage(), "error occurred");
        return buildResponseEntity(apiError);
    }

    //Case were provided link is already used as a shortened version for another link.
    @ExceptionHandler(ResourceAlreadyReservedException.class)
    protected ResponseEntity<Object> handleResourceAlreadyReservedException(
            ResourceAlreadyReservedException ex) {
        ApiError apiError = new ApiError(HttpStatusCode.valueOf(400), ex.getLocalizedMessage(), "error occurred");
        return buildResponseEntity(apiError);
    }

    //Case when link to shorten is not valid url
    @ExceptionHandler(InvalidRequestParamException.class)
    protected ResponseEntity<Object> handleInvalidRequestParamException(
            InvalidRequestParamException ex
    ) {
        ApiError apiError = new ApiError(HttpStatusCode.valueOf(400), ex.getLocalizedMessage(), "error occurred");
        return buildResponseEntity(apiError);
    }

    //Default exception handler.
    @ExceptionHandler({ Exception.class })
    public ResponseEntity<Object> handleAll(Exception ex, WebRequest request) {
        ApiError apiError = new ApiError(
                HttpStatusCode.valueOf(500), ex.getLocalizedMessage(), "error occurred");
        return buildResponseEntity(apiError);
    }

    private ResponseEntity<Object> buildResponseEntity(ApiError apiError) {
        return new ResponseEntity<>(apiError, apiError.getStatus());
    }
}