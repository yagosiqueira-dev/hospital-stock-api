package com.hospitalstock.api.dto.response;

import com.hospitalstock.api.entity.Medicamento;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * DTO de resposta usado nos endpoints de ALERTA:
 * - Estoque mínimo atingido
 * - Itens próximos da validade
 * <p>
 * É um DTO mais "enxuto" que o MedicamentoResponseDTO, focado só nas
 * informações relevantes para quem vai tomar uma ação rápida (repor
 * estoque ou verificar validade), sem sobrecarregar a resposta com
 * campos como descrição ou datas de auditoria.
 */
public record AlertaEstoqueResponseDTO(

        Long id,
        String nome,
        String lote,
        Integer quantidadeEstoque,
        Integer quantidadeMinima,
        LocalDate dataValidade,
        String mensagem   // Ex: "Estoque abaixo do mínimo" ou "Vence em 5 dia(s)"

) {

    /**
     * Cria o DTO de alerta para um item com estoque baixo.
     */
    public static AlertaEstoqueResponseDTO paraEstoqueMinimo(Medicamento m) {
        String mensagem = String.format(
                "Estoque abaixo do mínimo (atual: %d, mínimo: %d)",
                m.getQuantidadeEstoque(), m.getQuantidadeMinima()
        );
        return new AlertaEstoqueResponseDTO(
                m.getId(), m.getNome(), m.getLote(),
                m.getQuantidadeEstoque(), m.getQuantidadeMinima(),
                m.getDataValidade(), mensagem
        );
    }

    /**
     * Cria o DTO de alerta para um item próximo da validade,
     * calculando quantos dias faltam para vencer com ChronoUnit.DAYS.between
     * (forma correta e direta de calcular diferença de dias entre duas datas).
     */
    public static AlertaEstoqueResponseDTO paraValidade(Medicamento m) {
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), m.getDataValidade());

        String mensagem = diasRestantes < 0
                ? "Item vencido"
                : String.format("Vence em %d dia(s)", diasRestantes);

        return new AlertaEstoqueResponseDTO(
                m.getId(), m.getNome(), m.getLote(),
                m.getQuantidadeEstoque(), m.getQuantidadeMinima(),
                m.getDataValidade(), mensagem
        );
    }

}
