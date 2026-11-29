package com.financeiro.dto;

import com.financeiro.model.TipoTransacao;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String nome,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.00", inclusive = false, message = "O valor deve ser maior que zero")
        @Digits(integer = 13, fraction = 2, message = "O valor deve ter no máximo 2 casas decimais")
        BigDecimal valor,

        @NotNull(message = "O tipo é obrigatório (ENTRADA ou SAIDA)")
        TipoTransacao tipo,

        @NotNull(message = "A data é obrigatória (formato yyyy-MM-dd)")
        LocalDate data,

        @NotNull(message = "A categoria é obrigatória")
        Long categoriaId
) {}
