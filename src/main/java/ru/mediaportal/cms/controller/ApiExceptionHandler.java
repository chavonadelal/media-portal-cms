package ru.mediaportal.cms.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import ru.mediaportal.cms.dto.ApiError;
import ru.mediaportal.cms.service.ContentNotFoundException;
import ru.mediaportal.cms.service.DuplicateEpisodeException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(ContentNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ContentNotFoundException ex, HttpServletRequest request) {
        return error(404, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DuplicateEpisodeException.class)
    public ResponseEntity<ApiError> duplicate(DuplicateEpisodeException ex, HttpServletRequest request) {
        return error(400, "Проверьте поля запроса", request, Map.of("episodes", ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> conflict(HttpServletRequest request) {
        return error(409, "Конфликт данных при сохранении", request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception ex, HttpServletRequest request) {
        logger.error("Ошибка обработки запроса " + request.getRequestURI(), ex);
        return error(500, "Внутренняя ошибка сервера", request, Map.of());
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                            HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        String message = switch (status.value()) {
            case 400 -> "Некорректные параметры запроса";
            case 404 -> "Ресурс не найден";
            case 405 -> "Метод не поддерживается";
            case 406 -> "Запрошенный формат ответа не поддерживается";
            case 415 -> "Ожидается Content-Type application/json";
            default -> "Ошибка обработки запроса";
        };
        if (ex instanceof MethodArgumentNotValidException invalid) {
            message = "Проверьте поля запроса";
            invalid.getFieldErrors().forEach(e -> fields.putIfAbsent(e.getField(), e.getDefaultMessage()));
        } else if (ex instanceof HandlerMethodValidationException invalid) {
            message = "Проверьте поля запроса";
            for (var result : invalid.getParameterValidationResults()) {
                if (result instanceof ParameterErrors errors) {
                    errors.getFieldErrors().forEach(e -> fields.putIfAbsent(e.getField(), e.getDefaultMessage()));
                } else {
                    String name = result.getMethodParameter().getParameterName();
                    result.getResolvableErrors().forEach(e -> fields.putIfAbsent(name, e.getDefaultMessage()));
                }
            }
        } else if (ex instanceof HttpMessageNotReadableException) {
            message = "Проверьте JSON, типы полей и формат даты";
        }
        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        return new ResponseEntity<>(new ApiError(status.value(), message, path, fields), headers, status);
    }

    private ResponseEntity<ApiError> error(int status, String message, HttpServletRequest request,
                                            Map<String, String> fields) {
        return ResponseEntity.status(status).body(new ApiError(status, message, request.getRequestURI(), fields));
    }
}
