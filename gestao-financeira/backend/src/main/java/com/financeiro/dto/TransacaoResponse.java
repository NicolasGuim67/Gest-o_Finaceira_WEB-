package com.financeiro.dto;

import com.financeiro.model.TipoTransacao;
import com.financeiro.model.Transacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoResponse(
        Long id,
        String nome,
        BigDecimal valor,
        TipoTransacao tipo,
        LocalDate data,
        Long categoriaId,
        String categoriaNome
) {
    public static TransacaoResponse de(Transacao t) {
        return new TransacaoResponse(t.getId(), t.getNome(), t.getValor(), t.getTipo(),
                t.getData(), t.getCategoria().getId(), t.getCategoria().getNome());
    }
}
