package com.financeiro.service;

import com.financeiro.exception.RequisicaoInvalidaException;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

final class PeriodoUtil {

    private PeriodoUtil() {}

    static YearMonth parse(String mes) {
        try {
            return YearMonth.parse(mes);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new RequisicaoInvalidaException("Mês inválido. Use o formato yyyy-MM (ex.: 2026-10).");
        }
    }
}
