package com.hospitalstock.api.dto.request;

import com.hospitalstock.api.entity.enums.MovimentoTipo;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO usado para registrar uma movimentação de estoque (entrada ou saída)
 * de um medicamento já cadastrado.
 * <p>
 * Usado no endpoint POST /medicamentos/{id}/movimentacao
 * <p>
 * Note que este DTO NÃO recebe o id do medicamento - ele já vem da URL
 * (path variable), evitando redundância/inconsistência entre o id da URL
 * e um possível id diferente dentro do corpo da requisição.
 */
public record MovimentoEstoqueRequestDTO(

        @NotNull(message = "O tipo de movimentação é obrigatório (ENTRADA ou SAIDA)")
        MovimentoTipo tipo,

        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade

) {
}
