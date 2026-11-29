package com.financeiro.service;

import com.financeiro.dto.CategoriaRequest;
import com.financeiro.dto.CategoriaResponse;
import com.financeiro.exception.RecursoNaoEncontradoException;
import com.financeiro.exception.RequisicaoInvalidaException;
import com.financeiro.model.Categoria;
import com.financeiro.repository.CategoriaRepository;
import com.financeiro.repository.TransacaoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repo;
    private final TransacaoRepository transacaoRepo;

    public CategoriaService(CategoriaRepository repo, TransacaoRepository transacaoRepo) {
        this.repo = repo;
        this.transacaoRepo = transacaoRepo;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repo.findAll(Sort.by("nome")).stream().map(CategoriaResponse::de).toList();
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest req) {
        String nome = req.nome().trim();
        if (repo.existsByNomeIgnoreCase(nome)) {
            throw new RequisicaoInvalidaException("Já existe uma categoria chamada '" + nome + "'.");
        }
        return CategoriaResponse.de(repo.save(new Categoria(nome)));
    }

    @Transactional
    public void excluir(Long id) {
        if (!repo.existsById(id)) {
            throw new RecursoNaoEncontradoException("Categoria com id " + id + " não encontrada.");
        }
        if (transacaoRepo.existsByCategoriaId(id)) {
            throw new RequisicaoInvalidaException("Não é possível excluir: há transações usando esta categoria.");
        }
        repo.deleteById(id);
    }
}
