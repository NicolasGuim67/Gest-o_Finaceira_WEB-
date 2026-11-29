package com.financeiro.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(
        int status,
        String erro,
        String mensagem,
        Map<String, String> campos,
        LocalDateTime timestamp
) {
    public static ErroResponse de(int status, String erro, String mensagem, Map<String, String> campos) {
        return new ErroResponse(status, erro, mensagem, campos, LocalDateTime.now());
    }
}
