package com.hospitalstock.api.controller;

import com.hospitalstock.api.dto.request.MedicamentoRequestDTO;
import com.hospitalstock.api.dto.request.MovimentoEstoqueRequestDTO;
import com.hospitalstock.api.dto.response.AlertaEstoqueResponseDTO;
import com.hospitalstock.api.dto.response.MedicamentoResponseDTO;
import com.hospitalstock.api.dto.response.RelatorioEstoqueResponseDTO;
import com.hospitalstock.api.entity.enums.CategoriaMedicamento;
import com.hospitalstock.api.service.MedicamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST responsável por expor os endpoints HTTP relacionados
 * a medicamentos e materiais do estoque hospitalar.
 * <p>
 * Esta camada é intencionalmente "fina": ela apenas recebe a requisição,
 * delega para o {@link MedicamentoService} (que contém toda a regra de
 * negócio) e devolve a resposta HTTP com o status adequado. Não há
 * lógica de negócio aqui - isso é proposital (Single Responsibility Principle).
 * <p>
 * {@code @RestController} = {@code @Controller} + {@code @ResponseBody}:
 * todo retorno dos métodos é automaticamente serializado como JSON.
 */
@RestController
@RequestMapping("/api/medicamentos")
@Tag(name = "Medicamentos", description = "Gerenciamento de medicamentos e materiais do estoque hospitalar")
public class MedicamentoController {

    private final MedicamentoService service;

    public MedicamentoController(MedicamentoService service) {
        this.service = service;
    }

    // =====================================================================
    // CRUD
    // =====================================================================

    @PostMapping
    @Operation(summary = "Cadastrar novo medicamento", description = "Cria um novo medicamento ou material no estoque")
    public ResponseEntity<MedicamentoResponseDTO> criar(@Valid @RequestBody MedicamentoRequestDTO dto) {
        MedicamentoResponseDTO criado = service.criar(dto);
        // 201 Created é o status semanticamente correto para uma criação
        // bem-sucedida via POST (em vez do 200 genérico).
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @GetMapping
    @Operation(summary = "Listar todos os medicamentos", description = "Retorna todos os itens cadastrados no estoque")
    public ResponseEntity<List<MedicamentoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar medicamento por ID")
    public ResponseEntity<MedicamentoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar medicamento", description = "Atualiza todos os dados cadastrais de um medicamento existente")
    public ResponseEntity<MedicamentoResponseDTO> atualizar(
            @PathVariable Long id, @Valid @RequestBody MedicamentoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover medicamento")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        // 204 No Content: operação bem-sucedida, mas não há corpo de resposta a devolver.
        return ResponseEntity.noContent().build();
    }

    // =====================================================================
    // MOVIMENTAÇÃO DE ESTOQUE
    // =====================================================================

    @PostMapping("/{id}/movimentacao")
    @Operation(
            summary = "Registrar entrada ou saída de estoque",
            description = "Movimenta o estoque de um medicamento. Tipo ENTRADA soma, tipo SAIDA subtrai (validando saldo disponível)"
    )
    public ResponseEntity<MedicamentoResponseDTO> movimentarEstoque(
            @PathVariable Long id, @Valid @RequestBody MovimentoEstoqueRequestDTO dto) {
        return ResponseEntity.ok(service.movimentarEstoque(id, dto));
    }

    // =====================================================================
    // BUSCAS
    // =====================================================================

    @GetMapping("/buscar")
    @Operation(
            summary = "Busca avançada",
            description = "Busca combinada e opcional por nome (parcial), categoria e/ou lote. Parâmetros não informados são ignorados."
    )
    public ResponseEntity<List<MedicamentoResponseDTO>> buscarComFiltros(
            @Parameter(description = "Nome ou parte do nome do medicamento")
            @RequestParam(required = false) String nome,

            @Parameter(description = "Categoria do item")
            @RequestParam(required = false) CategoriaMedicamento categoria,

            @Parameter(description = "Número do lote")
            @RequestParam(required = false) String lote
    ) {
        return ResponseEntity.ok(service.buscarComFiltros(nome, categoria, lote));
    }

    // =====================================================================
    // ALERTAS E RELATÓRIOS
    // =====================================================================

    @GetMapping("/alertas/estoque-minimo")
    @Operation(
            summary = "Itens com estoque mínimo atingido",
            description = "Lista todos os itens cuja quantidade em estoque está em ou abaixo da quantidade mínima definida"
    )
    public ResponseEntity<List<AlertaEstoqueResponseDTO>> listarAlertaEstoqueMinimo() {
        return ResponseEntity.ok(service.listarAlertaEstoqueMinimo());
    }

    @GetMapping("/alertas/validade")
    @Operation(
            summary = "Itens próximos da validade",
            description = "Lista itens que vencem dentro do número de dias informado (padrão: 30 dias)"
    )
    public ResponseEntity<List<AlertaEstoqueResponseDTO>> listarProximosDaValidade(
            @Parameter(description = "Quantidade de dias para considerar 'próximo da validade'")
            @RequestParam(defaultValue = "30") long dias
    ) {
        return ResponseEntity.ok(service.listarProximosDaValidade(dias));
    }

    @GetMapping("/vencidos")
    @Operation(summary = "Itens vencidos", description = "Lista todos os itens cuja data de validade já passou")
    public ResponseEntity<List<MedicamentoResponseDTO>> listarVencidos() {
        return ResponseEntity.ok(service.listarVencidos());
    }

    @GetMapping("/relatorio")
    @Operation(
            summary = "Relatório consolidado do estoque",
            description = "Retorna totais gerais: itens cadastrados, estoque mínimo, vencidos, próximos da validade e distribuição por categoria"
    )
    public ResponseEntity<RelatorioEstoqueResponseDTO> gerarRelatorio() {
        return ResponseEntity.ok(service.gerarRelatorio());
    }

}
