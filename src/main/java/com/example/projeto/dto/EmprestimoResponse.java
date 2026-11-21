package com.example.projeto.dto;

import java.time.LocalDate;

public record EmprestimoResponse(
        Long id,
        Long equipamentoId,
        String equipamentoNome,
        Long colaboradorId,
        String colaboradorNome,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucao,
        boolean atrasado
) {
}