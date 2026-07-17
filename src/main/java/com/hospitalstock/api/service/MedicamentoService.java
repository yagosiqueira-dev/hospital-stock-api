package com.hospitalstock.api.service;

import com.hospitalstock.api.dto.request.MedicamentoRequestDTO;
import com.hospitalstock.api.dto.request.MovimentoEstoqueRequestDTO;
import com.hospitalstock.api.dto.response.AlertaEstoqueResponseDTO;
import com.hospitalstock.api.dto.response.MedicamentoResponseDTO;
import com.hospitalstock.api.dto.response.RelatorioEstoqueResponseDTO;
import com.hospitalstock.api.entity.enums.CategoriaMedicamento;

import java.util.List;

/**
 * Contrato (interface) do serviço de Medicamentos.
 * <p>
 * Define O QUE o sistema faz, sem se preocupar com COMO (isso fica a cargo
 * da implementação, {@link com.hospitalstock.api.service.impl.MedicamentoServiceImpl}).
 * <p>
 * O Controller depende apenas desta interface (Dependency Inversion Principle
 * do SOLID) - ele não sabe, e não precisa saber, qual implementação concreta
 * está por trás. Isso facilita testes e futuras trocas de implementação.
 */
public interface MedicamentoService {

    /**
     * Cadastra um novo medicamento no sistema.
     */
    MedicamentoResponseDTO criar(MedicamentoRequestDTO dto);

    /**
     * Busca um medicamento pelo seu ID.
     * Lança ResourceNotFoundException se não existir.
     */
    MedicamentoResponseDTO buscarPorId(Long id);

    /**
     * Lista todos os medicamentos cadastrados.
     */
    List<MedicamentoResponseDTO> listarTodos();

    /**
     * Atualiza os dados de um medicamento já existente.
     * Lança ResourceNotFoundException se o ID não existir.
     */
    MedicamentoResponseDTO atualizar(Long id, MedicamentoRequestDTO dto);

    /**
     * Remove um medicamento do sistema.
     * Lança ResourceNotFoundException se o ID não existir.
     */
    void deletar(Long id);

    /**
     * Registra uma movimentação de estoque (ENTRADA ou SAÍDA) para um medicamento.
     * Em caso de SAÍDA maior que o disponível, lança EstoqueInsuficienteException.
     */
    MedicamentoResponseDTO movimentarEstoque(Long id, MovimentoEstoqueRequestDTO dto);

    /**
     * Busca combinada e opcional por nome, categoria e/ou lote.
     * Qualquer um dos parâmetros pode vir nulo (o filtro correspondente é ignorado).
     */
    List<MedicamentoResponseDTO> buscarComFiltros(String nome, CategoriaMedicamento categoria, String lote);

    /**
     * Lista todos os itens cujo estoque está em ou abaixo do mínimo definido,
     * já formatados como alerta.
     */
    List<AlertaEstoqueResponseDTO> listarAlertaEstoqueMinimo();

    /**
     * Lista os itens que vencem dentro dos próximos {@code dias} informados,
     * já formatados como alerta.
     */
    List<AlertaEstoqueResponseDTO> listarProximosDaValidade(long dias);

    /**
     * Lista todos os itens já vencidos.
     */
    List<MedicamentoResponseDTO> listarVencidos();

    /**
     * Gera um relatório consolidado do estoque hospitalar (totais e agrupamentos).
     */
    RelatorioEstoqueResponseDTO gerarRelatorio();

}
