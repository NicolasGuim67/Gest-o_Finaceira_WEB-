package com.financeiro.service;

import com.financeiro.dto.CategoriaTotal;
import com.financeiro.dto.ResumoResponse;
import com.financeiro.model.TipoTransacao;
import com.financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class ResumoService {

    /** Saídas nesta categoria são tratadas como investimento no gráfico. */
    public static final String CATEGORIA_INVESTIMENTOS = "Investimentos";

    private final TransacaoRepository repo;

    public ResumoService(TransacaoRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public ResumoResponse resumoDoMes(String mes) {
        YearMonth ym = PeriodoUtil.parse(mes);
        LocalDate inicio = ym.atDay(1);
        LocalDate fim = ym.atEndOfMonth();

        BigDecimal entradas = repo.somarPorTipo(TipoTransacao.ENTRADA, inicio, fim);
        BigDecimal saidas = repo.somarPorTipo(TipoTransacao.SAIDA, inicio, fim);
        BigDecimal investido = repo.somarPorTipoECategoria(TipoTransacao.SAIDA, CATEGORIA_INVESTIMENTOS, inicio, fim);

        List<CategoriaTotal> porCategoria = repo.totaisPorCategoria(TipoTransacao.SAIDA, inicio, fim)
                .stream()
                .map(t -> new CategoriaTotal(t.getCategoria(), t.getTotal()))
                .toList();

        return new ResumoResponse(ym.toString(), entradas.subtract(saidas), entradas, saidas, investido, porCategoria);
    }
}
