package com.hospitalstock.api.dto.response;

import java.util.Map;

/**
 * DTO de resposta usado no endpoint de RELATÓRIO GERAL de estoque
 * (GET /medicamentos/relatorio).
 * <p>
 * Reúne números consolidados que dão uma visão executiva rápida do
 * estoque hospitalar - útil tanto para uso real quanto para você
 * demonstrar, no portfólio, a capacidade de gerar dados agregados
 * (não só CRUD simples).
 */
public record RelatorioEstoqueResponseDTO(

        long totalItensCadastrados,
        long totalItensEstoqueMinimo,
        long totalItensVencidos,
        long totalItensProximosValidade,
        long totalUnidadesEmEstoque,          // soma de quantidadeEstoque de todos os itens
        Map<String, Long> totalPorCategoria   // ex: { "MEDICAMENTO": 12, "MATERIAL_CIRURGICO": 5 }

) {
}
