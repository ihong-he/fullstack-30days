package dev.fullstack.procurement;

import org.springframework.http.HttpStatus;

import java.util.Map;

final class ApiProblem extends RuntimeException {
    final HttpStatus status;
    final String code;
    final Map<String, String> fields;

    private ApiProblem(HttpStatus status, String code, String message, Map<String, String> fields) {
        super(message);
        this.status = status;
        this.code = code;
        this.fields = fields;
    }

    static ApiProblem notFound(long id) {
        return new ApiProblem(HttpStatus.NOT_FOUND, "PURCHASE_NOT_FOUND", "申请不存在：" + id, Map.of());
    }

    static ApiProblem conflict(String message) {
        return new ApiProblem(HttpStatus.CONFLICT, "STATE_CONFLICT", message, Map.of());
    }

    static ApiProblem invalidReason() {
        return new ApiProblem(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "请求参数校验失败",
                Map.of("reason", "驳回时请填写原因"));
    }
}
