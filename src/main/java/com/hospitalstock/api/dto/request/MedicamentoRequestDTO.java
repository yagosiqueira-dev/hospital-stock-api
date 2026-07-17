package com.hospitalstock.api.dto.request;

import com.hospitalstock.api.entity.enums.CategoriaMedicamento;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) usado para RECEBER dados do cliente ao
 * criar ou atualizar um medicamento (POST /medicamentos e PUT /medicamentos/{id}).
 * <p>
 * Implementado como {@code record}: um recurso do Java (desde a versão 14, e estável
 * desde a 16) ideal para DTOs porque é imutável por natureza e o próprio compilador
 * já gera automaticamente o construtor, os getters (aqui chamados de "accessors",
 * ex: {@code nome()} em vez de {@code getNome()}), equals(), hashCode() e toString().
 * Não precisamos de Lombok aqui.
 * <p>
 * As anotações de Bean Validation abaixo são verificadas AUTOMATICAMENTE pelo Spring
 * assim que o Controller recebe a requisição, graças à anotação {@code @Valid} que
 * usaremos no parâmetro do método do Controller. Se alguma validação falhar, o Spring
 * lança uma {@code MethodArgumentNotValidException}, que o nosso GlobalExceptionHandler
 * vai capturar e transformar numa resposta HTTP 400 com mensagens claras.
 */
public record MedicamentoRequestDTO(

        @NotBlank(message = "O nome do medicamento é obrigatório")
        @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
        String nome,

        @NotNull(message = "A categoria é obrigatória")
        CategoriaMedicamento categoria,

        @NotBlank(message = "O lote é obrigatório")
        @Size(max = 50, message = "O lote deve ter no máximo 50 caracteres")
        String lote,

        @NotNull(message = "A quantidade em estoque é obrigatória")
        @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa")
        Integer quantidadeEstoque,

        @NotNull(message = "A quantidade mínima é obrigatória")
        @PositiveOrZero(message = "A quantidade mínima não pode ser negativa")
        Integer quantidadeMinima,

        @NotBlank(message = "A unidade de medida é obrigatória")
        @Size(max = 30, message = "A unidade de medida deve ter no máximo 30 caracteres")
        String unidadeMedida,

        @NotNull(message = "A data de validade é obrigatória")
        @FutureOrPresent(message = "A data de validade não pode estar no passado")
        LocalDate dataValidade,

        @Size(max = 150, message = "O fabricante deve ter no máximo 150 caracteres")
        String fabricante,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao

) {
}
