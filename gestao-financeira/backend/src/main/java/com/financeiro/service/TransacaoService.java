package com.financeiro.service;

import com.financeiro.dto.TransacaoRequest;
import com.financeiro.dto.TransacaoResponse;
import com.financeiro.exception.RecursoNaoEncontradoException;
import com.financeiro.model.Categoria;
import com.financeiro.model.Transacao;
import com.financeiro.repository.CategoriaRepository;
import com.financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class TransacaoService {

    private final TransacaoRepository repo;
    private final CategoriaRepository categoriaRepo;

    public TransacaoService(TransacaoRepository repo, CategoriaRepository categoriaRepo) {
        this.repo = repo;
        this.categoriaRepo = categoriaRepo;
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> listar(String mes) {
        List<Transacao> lista;
        if (mes == null || mes.isBlank()) {
            lista = repo.listarTodas();
        } else {
            YearMonth ym = PeriodoUtil.parse(mes);
            lista = repo.listarPorPeriodo(ym.atDay(1), ym.atEndOfMonth());
        }
        return lista.stream().map(TransacaoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public TransacaoResponse buscar(Long id) {
        return TransacaoResponse.de(obter(id));
    }

    @Transactional
    public TransacaoResponse criar(TransacaoRequest req) {
        Transacao t = new Transacao();
        preencher(t, req);
        return TransacaoResponse.de(repo.save(t));
    }

    @Transactional
    public TransacaoResponse atualizar(Long id, TransacaoRequest req) {
        Transacao t = obter(id);
        preencher(t, req);
        return TransacaoResponse.de(repo.save(t));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(obter(id));
    }

    private Transacao obter(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Transação com id " + id + " não encontrada."));
    }

    private void preencher(Transacao t, TransacaoRequest req) {
        Categoria categoria = categoriaRepo.findById(req.categoriaId()).orElseThrow(() ->
                new RecursoNaoEncontradoException("Categoria com id " + req.categoriaId() + " não encontrada."));
        t.setNome(req.nome().trim());
        t.setValor(req.valor());
        t.setTipo(req.tipo());
        t.setData(req.data());
        t.setCategoria(categoria);
    }
}
