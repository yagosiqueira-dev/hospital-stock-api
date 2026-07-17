package com.hospitalstock.api.service;

import com.hospitalstock.api.dto.request.MedicamentoRequestDTO;
import com.hospitalstock.api.dto.request.MovimentoEstoqueRequestDTO;
import com.hospitalstock.api.dto.response.MedicamentoResponseDTO;
import com.hospitalstock.api.entity.Medicamento;
import com.hospitalstock.api.entity.enums.CategoriaMedicamento;
import com.hospitalstock.api.entity.enums.MovimentoTipo;
import com.hospitalstock.api.exception.EstoqueInsuficienteException;
import com.hospitalstock.api.exception.ResourceNotFoundException;
import com.hospitalstock.api.repository.MedicamentoRepository;
import com.hospitalstock.api.service.impl.MedicamentoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários da camada de Service (MedicamentoServiceImpl).
 * <p>
 * São testes UNITÁRIOS (não de integração): o MedicamentoRepository é
 * "mocado" (simulado) com o Mockito, então NENHUM banco de dados real é
 * necessário para rodar esta classe - ela roda isolada, rápida, e valida
 * apenas a LÓGICA DE NEGÓCIO do Service.
 * <p>
 * {@code @ExtendWith(MockitoExtension.class)} conecta o JUnit 5 ao Mockito,
 * habilitando o processamento das anotações {@code @Mock} e {@code @InjectMocks}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do MedicamentoServiceImpl")
class MedicamentoServiceImplTest {

    // Cria uma implementação FALSA (mock) do repository - não acessa banco nenhum,
    // e devolve exatamente o que programarmos com Mockito.when(...).
    @Mock
    private MedicamentoRepository repository;

    // Cria uma instância REAL de MedicamentoServiceImpl, injetando automaticamente
    // o 'repository' mocado acima no seu construtor. É o service de verdade que
    // vamos testar, só que operando sobre um repository falso.
    @InjectMocks
    private MedicamentoServiceImpl service;

    // Objeto reutilizado em vários testes, montado antes de cada teste rodar.
    private Medicamento medicamentoExistente;

    /**
     * {@code @BeforeEach} roda antes de CADA método de teste, garantindo que
     * cada teste comece com um cenário limpo e previsível (evita que um teste
     * "vaze" estado para o próximo).
     */
    @BeforeEach
    void setUp() {
        medicamentoExistente = Medicamento.builder()
                .id(1L)
                .nome("Dipirona Sódica 500mg")
                .categoria(CategoriaMedicamento.MEDICAMENTO)
                .lote("LT-2026-001")
                .quantidadeEstoque(100)
                .quantidadeMinima(20)
                .unidadeMedida("caixa")
                .dataValidade(LocalDate.now().plusMonths(12))
                .fabricante("EMS")
                .descricao("Analgésico e antitérmico")
                .build();
    }

    // =====================================================================
    // CRIAR
    // =====================================================================

    @Test
    @DisplayName("Deve criar um medicamento com sucesso e retornar o DTO correspondente")
    void deveCriarMedicamentoComSucesso() {
        // Arrange (organiza o cenário do teste)
        MedicamentoRequestDTO request = new MedicamentoRequestDTO(
                "Amoxicilina 500mg", CategoriaMedicamento.MEDICAMENTO, "LT-2026-002",
                50, 10, "caixa", LocalDate.now().plusMonths(6), "Medley", "Antibiótico"
        );
        // Programa o mock: sempre que repository.save(qualquerMedicamento) for chamado,
        // devolve um Medicamento com id = 1L preenchido (simulando o que o banco faria).
        when(repository.save(any(Medicamento.class))).thenAnswer(invocation -> {
            Medicamento m = invocation.getArgument(0);
            m.setId(1L);
            return m;
        });

        // Act (executa a ação que queremos testar)
        MedicamentoResponseDTO resultado = service.criar(request);

        // Assert (verifica se o resultado é o esperado)
        assertThat(resultado).isNotNull();
        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.nome()).isEqualTo("Amoxicilina 500mg");
        assertThat(resultado.quantidadeEstoque()).isEqualTo(50);

        // Verifica que o método save() do repository foi realmente chamado exatamente uma vez.
        verify(repository, times(1)).save(any(Medicamento.class));
    }

    // =====================================================================
    // BUSCAR POR ID
    // =====================================================================

    @Test
    @DisplayName("Deve retornar o medicamento quando o ID existir")
    void deveBuscarMedicamentoPorIdComSucesso() {
        when(repository.findById(1L)).thenReturn(Optional.of(medicamentoExistente));

        MedicamentoResponseDTO resultado = service.buscarPorId(1L);

        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.nome()).isEqualTo("Dipirona Sódica 500mg");
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando o ID não existir")
    void deveLancarExcecaoAoBuscarIdInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // assertThatThrownBy executa a ação e verifica que uma exceção específica
        // foi lançada, além de checar a mensagem - útil para garantir que o
        // usuário final da API recebe uma mensagem de erro clara.
        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // =====================================================================
    // MOVIMENTAÇÃO DE ESTOQUE
    // =====================================================================

    @Test
    @DisplayName("Deve somar corretamente o estoque em uma movimentação de ENTRADA")
    void deveAdicionarEstoqueEmMovimentacaoDeEntrada() {
        when(repository.findById(1L)).thenReturn(Optional.of(medicamentoExistente));
        when(repository.save(any(Medicamento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MovimentoEstoqueRequestDTO movimento = new MovimentoEstoqueRequestDTO(MovimentoTipo.ENTRADA, 30);

        MedicamentoResponseDTO resultado = service.movimentarEstoque(1L, movimento);

        // Estoque inicial era 100, entrada de 30 -> esperado 130
        assertThat(resultado.quantidadeEstoque()).isEqualTo(130);
    }

    @Test
    @DisplayName("Deve subtrair corretamente o estoque em uma movimentação de SAÍDA válida")
    void deveSubtrairEstoqueEmMovimentacaoDeSaida() {
        when(repository.findById(1L)).thenReturn(Optional.of(medicamentoExistente));
        when(repository.save(any(Medicamento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MovimentoEstoqueRequestDTO movimento = new MovimentoEstoqueRequestDTO(MovimentoTipo.SAIDA, 40);

        MedicamentoResponseDTO resultado = service.movimentarEstoque(1L, movimento);

        // Estoque inicial era 100, saída de 40 -> esperado 60
        assertThat(resultado.quantidadeEstoque()).isEqualTo(60);
    }

    @Test
    @DisplayName("Deve lançar EstoqueInsuficienteException ao tentar saída maior que o disponível")
    void deveLancarExcecaoAoTentarSaidaMaiorQueEstoqueDisponivel() {
        when(repository.findById(1L)).thenReturn(Optional.of(medicamentoExistente));

        // Estoque disponível é 100, tentando dar saída de 500 -> deve falhar
        MovimentoEstoqueRequestDTO movimento = new MovimentoEstoqueRequestDTO(MovimentoTipo.SAIDA, 500);

        assertThatThrownBy(() -> service.movimentarEstoque(1L, movimento))
                .isInstanceOf(EstoqueInsuficienteException.class)
                .hasMessageContaining("Dipirona Sódica 500mg");

        // Garante que, como a validação falhou ANTES de persistir, o save()
        // nunca chegou a ser chamado - importante para garantir que nenhum
        // dado inconsistente seria gravado no banco.
        verify(repository, never()).save(any(Medicamento.class));
    }

    // =====================================================================
    // DELETAR
    // =====================================================================

    @Test
    @DisplayName("Deve deletar um medicamento existente com sucesso")
    void deveDeletarMedicamentoComSucesso() {
        when(repository.findById(1L)).thenReturn(Optional.of(medicamentoExistente));
        doNothing().when(repository).delete(medicamentoExistente);

        service.deletar(1L);

        verify(repository, times(1)).delete(medicamentoExistente);
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao tentar deletar ID inexistente")
    void deveLancarExcecaoAoDeletarIdInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deletar(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        // Garante que delete() nunca é chamado quando o item não existe.
        verify(repository, never()).delete(any(Medicamento.class));
    }

    // =====================================================================
    // ALERTA DE ESTOQUE MÍNIMO
    // =====================================================================

    @Test
    @DisplayName("Deve retornar apenas os itens com estoque em ou abaixo do mínimo")
    void deveListarApenasItensComEstoqueMinimo() {
        Medicamento comEstoqueBaixo = Medicamento.builder()
                .id(2L)
                .nome("Fio de Sutura")
                .categoria(CategoriaMedicamento.MATERIAL_CIRURGICO)
                .lote("LT-2026-003")
                .quantidadeEstoque(5)
                .quantidadeMinima(50) // 5 <= 50 -> deve aparecer no alerta
                .unidadeMedida("unidade")
                .dataValidade(LocalDate.now().plusYears(1))
                .build();

        when(repository.findItensComEstoqueMinimo()).thenReturn(List.of(comEstoqueBaixo));

        var resultado = service.listarAlertaEstoqueMinimo();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).nome()).isEqualTo("Fio de Sutura");
        assertThat(resultado.get(0).mensagem()).contains("Estoque abaixo do mínimo");
    }

}
