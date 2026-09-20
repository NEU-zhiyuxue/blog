package com.techblog.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleApi(ApiException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getHttpStatus());
        if (status == null) {
            status = HttpStatus.BAD_REQUEST;
        }
        return Mono.just(ResponseEntity.status(status)
                .body(Map.of(
                        "ok", false,
                        "code", ex.getCode(),
                        "message", ex.getMessage() == null ? "" : ex.getMessage()
                )));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleBind(WebExchangeBindException ex) {
        String msg = ex.getAllErrors().isEmpty() ? "参数错误" : ex.getAllErrors().get(0).getDefaultMessage();
        return Mono.just(ResponseEntity.badRequest().body(Map.of(
                "ok", false,
                "code", "BAD_REQUEST",
                "message", msg == null ? "参数错误" : msg
        )));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleOther(Exception ex) {
        return Mono.just(ResponseEntity.status(500).body(Map.of(
                "ok", false,
                "code", "INTERNAL",
                "message", ex.getMessage() == null ? "内部错误" : ex.getMessage()
        )));
    }
}
