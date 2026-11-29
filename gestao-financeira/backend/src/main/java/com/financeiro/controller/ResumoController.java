package com.financeiro.controller;

import com.financeiro.dto.ResumoResponse;
import com.financeiro.service.ResumoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resumo")
public class ResumoController {

    private final ResumoService service;

    public ResumoController(ResumoService service) {
        this.service = service;
    }

    /** GET /api/resumo?mes=2026-10 */
    @GetMapping
    public ResumoResponse resumo(@RequestParam String mes) {
        return service.resumoDoMes(mes);
    }
}
