package devops.devoir01.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class ApiErrors {

    static ResponseEntity<Map<String, String>> error(HttpStatus status, String code) {
        return ResponseEntity.status(status).body(Map.of("error", code));
    }

    static ResponseEntity<Map<String, String>> params() {
        return error(HttpStatus.BAD_REQUEST, "PARAMS_NOT_VALID");
    }

    static ResponseEntity<Map<String, String>> body() {
        return error(HttpStatus.BAD_REQUEST, "BODY_NOT_VALID");
    }

    static ResponseEntity<Map<String, String>> notFound() {
        return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }

    static boolean validId(String id) {
        return id != null && id.matches(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"
        );
    }

    static String normalizedId(String id) {
        return id.toLowerCase(Locale.ROOT);
    }

    static boolean invalidPage(int page, int limit) {
        return page < 0 || limit < 1;
    }

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        HttpMessageNotReadableException.class
    })
    public ResponseEntity<Map<String, String>> invalidBody(Exception exception) {
        return body();
    }

    @ExceptionHandler({
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class
    })
    public ResponseEntity<Map<String, String>> invalidParameters(Exception exception) {
        return params();
    }

    @ExceptionHandler({
        NoHandlerFoundException.class,
        NoResourceFoundException.class
    })
    public ResponseEntity<Map<String, String>> invalidPath(Exception exception) {
        return error(HttpStatus.NOT_FOUND, "PATH_NOT_FOUND");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, String>> wrongMethod(Exception exception) {
        return error(HttpStatus.METHOD_NOT_ALLOWED, "PATH_NOT_FOUND");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, String>> wrongContentType(Exception exception) {
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "BODY_NOT_VALID");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> serverError(Exception exception) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "SERVER_ERROR");
    }
}
