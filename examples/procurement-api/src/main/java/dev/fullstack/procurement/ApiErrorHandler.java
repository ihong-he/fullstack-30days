package dev.fullstack.procurement;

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
class ApiErrorHandler {
    record ErrorBody(String code, String message, Map<String, String> fields) {}

    @ExceptionHandler(ApiProblem.class)
    ResponseEntity<ErrorBody> businessProblem(ApiProblem problem) {
        return ResponseEntity.status(problem.status)
                .body(new ErrorBody(problem.code, problem.getMessage(), problem.fields));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> invalidBody(MethodArgumentNotValidException exception) {
        Map<String, String> fields = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error -> {
            String message = error.getDefaultMessage();
            fields.putIfAbsent(error.getField(), message == null ? "值无效" : message);
        });
        return ResponseEntity.badRequest().body(new ErrorBody("VALIDATION_ERROR", "请求参数校验失败", fields));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ResponseEntity<ErrorBody> invalidParameters(HandlerMethodValidationException exception) {
        if (exception.isForReturnValue()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorBody("INTERNAL_ERROR", "服务处理失败", Map.of()));
        }
        return ResponseEntity.badRequest()
                .body(new ErrorBody("VALIDATION_ERROR", "请求参数超出有效范围", Map.of()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorBody> malformedRequest(Exception exception) {
        return ResponseEntity.badRequest()
                .body(new ErrorBody("MALFORMED_REQUEST", "请求格式或参数类型错误", Map.of()));
    }
}
