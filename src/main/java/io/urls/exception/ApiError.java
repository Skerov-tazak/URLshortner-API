package io.urls.exception;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.http.HttpStatusCode;

import java.util.Arrays;
import java.util.List;

import java.time.LocalDateTime;

@Data
public class ApiError {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy hh:mm:ss")
    private LocalDateTime timestamp;
    private HttpStatusCode status;
    private String message;
    //List of errors is useful while overriding methods from parent class in GlobalExceptionHandler, because
    //some exceptions contain more than one message.
    private List<String> errors;

    public ApiError() {
        timestamp = LocalDateTime.now();
    }

    public ApiError(HttpStatusCode status, String message, String error) {
        this();
        this.status = status;
        this.message = message;
        this.errors = Arrays.asList(error);
    }

    public ApiError(HttpStatusCode status, String message, List<String> errors) {
        this();
        this.status = status;
        this.message = message;
        this.errors = errors;
    }
}