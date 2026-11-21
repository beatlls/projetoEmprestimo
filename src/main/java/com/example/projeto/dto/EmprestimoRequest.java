package com.example.projeto.dto;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequest(
        @NotNull(message = "O equipamentoId é obrigatório.") Long equipamentoId,
        @NotNull(message = "O colaboradorId é obrigatório.") Long colaboradorId
) {
}
