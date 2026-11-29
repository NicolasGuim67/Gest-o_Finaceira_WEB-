package com.financeiro.repository;

import com.financeiro.model.TipoTransacao;
import com.financeiro.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    @Query("select t from Transacao t join fetch t.categoria order by t.data desc, t.id desc")
    List<Transacao> listarTodas();

    @Query("select t from Transacao t join fetch t.categoria " +
           "where t.data between :inicio and :fim order by t.data desc, t.id desc")
    List<Transacao> listarPorPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("select coalesce(sum(t.valor), 0) from Transacao t " +
           "where t.tipo = :tipo and t.data between :inicio and :fim")
    BigDecimal somarPorTipo(@Param("tipo") TipoTransacao tipo,
                            @Param("inicio") LocalDate inicio,
                            @Param("fim") LocalDate fim);

    @Query("select coalesce(sum(t.valor), 0) from Transacao t " +
           "where t.tipo = :tipo and lower(t.categoria.nome) = lower(:categoria) " +
           "and t.data between :inicio and :fim")
    BigDecimal somarPorTipoECategoria(@Param("tipo") TipoTransacao tipo,
                                      @Param("categoria") String categoria,
                                      @Param("inicio") LocalDate inicio,
                                      @Param("fim") LocalDate fim);

    @Query("select t.categoria.nome as categoria, sum(t.valor) as total from Transacao t " +
           "where t.tipo = :tipo and t.data between :inicio and :fim " +
           "group by t.categoria.nome order by sum(t.valor) desc")
    List<TotalPorCategoria> totaisPorCategoria(@Param("tipo") TipoTransacao tipo,
                                               @Param("inicio") LocalDate inicio,
                                               @Param("fim") LocalDate fim);

    boolean existsByCategoriaId(Long categoriaId);
}
