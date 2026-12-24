package dev.fullstack.weblab;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
class LabErrorHandler {
    record ErrorBody(String code, String message, Map<String, String> fields) {}

    @ExceptionHandler(PurchaseNotFound.class)
    ResponseEntity<ErrorBody> missing(PurchaseNotFound error) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorBody("PURCHASE_NOT_FOUND", error.getMessage(), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> invalidBody(MethodArgumentNotValidException error) {
        Map<String, String> fields = new LinkedHashMap<>();
        error.getBindingResult().getFieldErrors().forEach(field -> {
            String message = field.getDefaultMessage();
            fields.putIfAbsent(field.getField(), message == null ? "值无效" : message);
        });
        return ResponseEntity.badRequest()
                .body(new ErrorBody("VALIDATION_ERROR", "请求参数校验失败", fields));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ResponseEntity<ErrorBody> invalidParameters(HandlerMethodValidationException error) {
        if (error.isForReturnValue()) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorBody("INTERNAL_ERROR", "服务处理失败", Map.of()));
        }
        return ResponseEntity.badRequest()
                .body(new ErrorBody("VALIDATION_ERROR", "请求参数超出有效范围", Map.of()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorBody> malformedRequest(Exception error) {
        return ResponseEntity.badRequest()
                .body(new ErrorBody("MALFORMED_REQUEST", "请求格式或参数类型错误", Map.of()));
    }
}
