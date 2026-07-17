package com.hospitalstock.api.service.impl;

import com.hospitalstock.api.dto.request.MedicamentoRequestDTO;
import com.hospitalstock.api.dto.request.MovimentoEstoqueRequestDTO;
import com.hospitalstock.api.dto.response.AlertaEstoqueResponseDTO;
import com.hospitalstock.api.dto.response.MedicamentoResponseDTO;
import com.hospitalstock.api.dto.response.RelatorioEstoqueResponseDTO;
import com.hospitalstock.api.entity.Medicamento;
import com.hospitalstock.api.entity.enums.CategoriaMedicamento;
import com.hospitalstock.api.entity.enums.MovimentoTipo;
import com.hospitalstock.api.exception.EstoqueInsuficienteException;
import com.hospitalstock.api.exception.ResourceNotFoundException;
import com.hospitalstock.api.repository.MedicamentoRepository;
import com.hospitalstock.api.service.MedicamentoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementação da lógica de negócio de Medicamentos.
 * <p>
 * A anotação {@code @Service} marca esta classe como um "bean" gerenciado
 * pelo Spring (um Componente de camada de serviço), permitindo que ela seja
 * injetada em outras classes (como o Controller) via injeção de dependência.
 */
@Service
public class MedicamentoServiceImpl implements MedicamentoService {

    // 'final' + injeção via CONSTRUTOR (em vez de @Autowired em campo):
    // - Torna a dependência imutável e explícita
    // - Permite instanciar esta classe manualmente em testes unitários,
    //   sem precisar subir o contexto do Spring (ex: 'new MedicamentoServiceImpl(mockRepository)')
    private final MedicamentoRepository repository;

    public MedicamentoServiceImpl(MedicamentoRepository repository) {
        this.repository = repository;
    }

    // =====================================================================
    // CRUD
    // =====================================================================

    @Override
    @Transactional // Garante atomicidade: se algo falhar, o Spring desfaz (rollback) o INSERT
    public MedicamentoResponseDTO criar(MedicamentoRequestDTO dto) {
        Medicamento medicamento = Medicamento.builder()
                .nome(dto.nome())
                .categoria(dto.categoria())
                .lote(dto.lote())
                .quantidadeEstoque(dto.quantidadeEstoque())
                .quantidadeMinima(dto.quantidadeMinima())
                .unidadeMedida(dto.unidadeMedida())
                .dataValidade(dto.dataValidade())
                .fabricante(dto.fabricante())
                .descricao(dto.descricao())
                .build();

        Medicamento salvo = repository.save(medicamento);
        return MedicamentoResponseDTO.from(salvo);
    }

    @Override
    public MedicamentoResponseDTO buscarPorId(Long id) {
        Medicamento medicamento = buscarEntidadePorId(id);
        return MedicamentoResponseDTO.from(medicamento);
    }

    @Override
    public List<MedicamentoResponseDTO> listarTodos() {
        return repository.findAll().stream()
                .map(MedicamentoResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MedicamentoResponseDTO atualizar(Long id, MedicamentoRequestDTO dto) {
        Medicamento medicamento = buscarEntidadePorId(id);

        // Atualiza campo a campo. Como 'medicamento' é uma entidade JPA
        // já "gerenciada" (managed) pelo contexto de persistência dentro
        // desta transação, o Hibernate detecta as mudanças automaticamente
        // e gera o UPDATE ao final do método (dirty checking) - não
        // precisamos chamar repository.save() explicitamente aqui, mas
        // chamamos mesmo assim por clareza e para obter o retorno atualizado.
        medicamento.setNome(dto.nome());
        medicamento.setCategoria(dto.categoria());
        medicamento.setLote(dto.lote());
        medicamento.setQuantidadeEstoque(dto.quantidadeEstoque());
        medicamento.setQuantidadeMinima(dto.quantidadeMinima());
        medicamento.setUnidadeMedida(dto.unidadeMedida());
        medicamento.setDataValidade(dto.dataValidade());
        medicamento.setFabricante(dto.fabricante());
        medicamento.setDescricao(dto.descricao());

        Medicamento atualizado = repository.save(medicamento);
        return MedicamentoResponseDTO.from(atualizado);
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        Medicamento medicamento = buscarEntidadePorId(id);
        repository.delete(medicamento);
    }

    // =====================================================================
    // MOVIMENTAÇÃO DE ESTOQUE
    // =====================================================================

    @Override
    @Transactional
    public MedicamentoResponseDTO movimentarEstoque(Long id, MovimentoEstoqueRequestDTO dto) {
        Medicamento medicamento = buscarEntidadePorId(id);

        if (dto.tipo() == MovimentoTipo.ENTRADA) {
            medicamento.adicionarEstoque(dto.quantidade());
        } else {
            // Verificamos ANTES de chamar removerEstoque() para lançar a
            // exceção de negócio específica da API (EstoqueInsuficienteException),
            // que o GlobalExceptionHandler converte em HTTP 409.
            // (O método removerEstoque() da entidade tem uma proteção própria
            // com IllegalStateException, como uma segunda camada de segurança,
            // mas aqui na Service tratamos o cenário esperado de forma explícita.)
            if (dto.quantidade() > medicamento.getQuantidadeEstoque()) {
                throw new EstoqueInsuficienteException(
                        medicamento.getNome(),
                        medicamento.getQuantidadeEstoque(),
                        dto.quantidade()
                );
            }
            medicamento.removerEstoque(dto.quantidade());
        }

        Medicamento atualizado = repository.save(medicamento);
        return MedicamentoResponseDTO.from(atualizado);
    }

    // =====================================================================
    // BUSCAS
    // =====================================================================

    @Override
    public List<MedicamentoResponseDTO> buscarComFiltros(String nome, CategoriaMedicamento categoria, String lote) {
        return repository.buscarComFiltros(nome, categoria, lote).stream()
                .map(MedicamentoResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertaEstoqueResponseDTO> listarAlertaEstoqueMinimo() {
        return repository.findItensComEstoqueMinimo().stream()
                .map(AlertaEstoqueResponseDTO::paraEstoqueMinimo)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertaEstoqueResponseDTO> listarProximosDaValidade(long dias) {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(dias);

        return repository.findByDataValidadeBetween(hoje, limite).stream()
                .map(AlertaEstoqueResponseDTO::paraValidade)
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicamentoResponseDTO> listarVencidos() {
        return repository.findByDataValidadeBefore(LocalDate.now()).stream()
                .map(MedicamentoResponseDTO::from)
                .collect(Collectors.toList());
    }

    // =====================================================================
    // RELATÓRIO
    // =====================================================================

    @Override
    public RelatorioEstoqueResponseDTO gerarRelatorio() {
        List<Medicamento> todos = repository.findAll();

        long totalItensCadastrados = todos.size();

        long totalItensEstoqueMinimo = todos.stream()
                .filter(Medicamento::isEstoqueMinimo)
                .count();

        long totalItensVencidos = todos.stream()
                .filter(Medicamento::isVencido)
                .count();

        long totalItensProximosValidade = todos.stream()
                .filter(m -> m.isProximoDaValidade(30)) // padrão: próximos 30 dias
                .count();

        long totalUnidadesEmEstoque = todos.stream()
                .mapToLong(Medicamento::getQuantidadeEstoque)
                .sum();

        // Agrupa a contagem de itens por categoria (ex: { MEDICAMENTO: 12, MATERIAL_CIRURGICO: 5 })
        Map<String, Long> totalPorCategoria = todos.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getCategoria().name(),
                        Collectors.counting()
                ));

        return new RelatorioEstoqueResponseDTO(
                totalItensCadastrados,
                totalItensEstoqueMinimo,
                totalItensVencidos,
                totalItensProximosValidade,
                totalUnidadesEmEstoque,
                totalPorCategoria
        );
    }

    // =====================================================================
    // MÉTODO AUXILIAR PRIVADO
    // =====================================================================

    /**
     * Busca a entidade Medicamento pelo ID, lançando ResourceNotFoundException
     * caso não exista. Centralizado aqui para não repetir esse trecho em
     * todo método que precisa buscar por ID antes de operar (DRY - Don't
     * Repeat Yourself).
     */
    private Medicamento buscarEntidadePorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento", "id", id));
    }

}
