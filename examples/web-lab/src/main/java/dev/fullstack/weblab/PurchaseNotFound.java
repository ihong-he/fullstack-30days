package dev.fullstack.weblab;

final class PurchaseNotFound extends RuntimeException {
    PurchaseNotFound(long id) {
        super("申请不存在：" + id);
    }
}
