package com.financeiro.config;

import com.financeiro.model.Categoria;
import com.financeiro.repository.CategoriaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner categoriasIniciais(CategoriaRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            List.of("Salário", "Mercado", "Lazer", "Moradia", "Transporte", "Saúde", "Investimentos")
                    .forEach(nome -> repo.save(new Categoria(nome)));
        };
    }
}
