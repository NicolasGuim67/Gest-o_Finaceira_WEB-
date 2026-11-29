package com.financeiro.dto;

import java.math.BigDecimal;
import java.util.List;

public record ResumoResponse(
        String mes,
        BigDecimal saldo,
        BigDecimal totalEntradas,
        BigDecimal totalSaidas,
        BigDecimal totalInvestido,
        List<CategoriaTotal> saidasPorCategoria
) {}
