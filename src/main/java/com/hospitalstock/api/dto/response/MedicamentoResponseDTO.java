package com.hospitalstock.api.dto.response;

import com.hospitalstock.api.entity.Medicamento;
import com.hospitalstock.api.entity.enums.CategoriaMedicamento;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO usado para ENVIAR dados ao cliente, representando um medicamento.
 * <p>
 * Separar o Response do Request (mesmo que pareçam parecidos) é proposital:
 * o Response inclui campos que o cliente nunca ENVIA, mas que a API DEVOLVE,
 * como {@code id}, {@code dataCadastro}, {@code dataAtualizacao} e os campos
 * calculados {@code estoqueMinimo} e {@code vencido} (ver método 'from' abaixo).
 */
public record MedicamentoResponseDTO(

        Long id,
        String nome,
        CategoriaMedicamento categoria,
        String lote,
        Integer quantidadeEstoque,
        Integer quantidadeMinima,
        String unidadeMedida,
        LocalDate dataValidade,
        String fabricante,
        String descricao,
        LocalDateTime dataCadastro,
        LocalDateTime dataAtualizacao,

        // Campos calculados, que poupam o front-end de reimplementar essa lógica:
        boolean estoqueMinimo,   // true se quantidadeEstoque <= quantidadeMinima
        boolean vencido          // true se dataValidade já passou

) {

    /**
     * Método de fábrica ("factory method") que converte uma Entity (Medicamento)
     * no seu respectivo DTO de resposta.
     * <p>
     * Centralizar essa conversão aqui (em vez de espalhar ".getNome()", ".getId()"
     * pelo Service ou Controller) segue o princípio de responsabilidade única (SRP):
     * quem sabe converter Medicamento -> MedicamentoResponseDTO é o próprio DTO.
     */
    public static MedicamentoResponseDTO from(Medicamento medicamento) {
        return new MedicamentoResponseDTO(
                medicamento.getId(),
                medicamento.getNome(),
                medicamento.getCategoria(),
                medicamento.getLote(),
                medicamento.getQuantidadeEstoque(),
                medicamento.getQuantidadeMinima(),
                medicamento.getUnidadeMedida(),
                medicamento.getDataValidade(),
                medicamento.getFabricante(),
                medicamento.getDescricao(),
                medicamento.getDataCadastro(),
                medicamento.getDataAtualizacao(),
                medicamento.isEstoqueMinimo(),
                medicamento.isVencido()
        );
    }

}
