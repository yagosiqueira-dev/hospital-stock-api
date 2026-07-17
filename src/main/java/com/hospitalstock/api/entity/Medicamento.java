package com.hospitalstock.api.entity;

import com.hospitalstock.api.entity.enums.CategoriaMedicamento;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidade que representa um item de estoque do hospital
 * (medicamento, material cirúrgico, material hospitalar ou equipamento médico).
 * <p>
 * Cada instância desta classe corresponde a uma LINHA na tabela "medicamentos"
 * do banco MySQL. O Hibernate é responsável por converter objetos Java <-> linhas SQL
 * (esse processo é chamado de ORM - Object-Relational Mapping).
 */
@Entity
@Table(name = "medicamentos")
@Getter
@Setter
@NoArgsConstructor   // Construtor vazio: exigido pelo JPA para instanciar a entidade via reflexão
@AllArgsConstructor  // Construtor com todos os campos: útil para testes e para o @Builder
@Builder             // Permite criar objetos de forma fluente: Medicamento.builder().nome("...").build()
@EqualsAndHashCode(of = "id") // Considera apenas o ID na comparação, evitando problemas de performance/loop em entidades JPA
public class Medicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Delega ao MySQL a geração do ID (AUTO_INCREMENT)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    /**
     * Categoria do item (MEDICAMENTO, MATERIAL_CIRURGICO, etc).
     * EnumType.STRING garante que o valor seja salvo como texto legível no banco
     * (ex: "MEDICAMENTO"), em vez do índice numérico do enum (0, 1, 2...),
     * que quebraria caso a ordem do enum mudasse no futuro.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CategoriaMedicamento categoria;

    /**
     * Número do lote de fabricação. Fundamental em ambiente hospitalar
     * para rastreabilidade (ex: em caso de recall de um lote específico).
     */
    @Column(nullable = false, length = 50)
    private String lote;

    /**
     * Quantidade atual em estoque. Nunca deve ficar negativa — essa regra
     * é validada na camada de Service antes de qualquer saída de estoque.
     */
    @Column(name = "quantidade_estoque", nullable = false)
    private Integer quantidadeEstoque;

    /**
     * Quantidade mínima desejada em estoque. Quando quantidadeEstoque
     * ficar abaixo (ou igual) a este valor, o item entra no relatório
     * de "alerta de estoque mínimo".
     */
    @Column(name = "quantidade_minima", nullable = false)
    private Integer quantidadeMinima;

    /**
     * Unidade de medida do item: "unidade", "caixa", "ampola", "frasco", "pacote", etc.
     */
    @Column(name = "unidade_medida", nullable = false, length = 30)
    private String unidadeMedida;

    /**
     * Data de validade do item. Usada na busca de itens
     * próximos do vencimento (ex: vencendo nos próximos 30 dias).
     */
    @Column(name = "data_validade", nullable = false)
    private LocalDate dataValidade;

    @Column(length = 150)
    private String fabricante;

    @Column(length = 500)
    private String descricao;

    /**
     * Timestamp de criação do registro, preenchido automaticamente pelo Hibernate
     * na primeira vez que a entidade é salva (INSERT). Nunca é alterado depois.
     */
    @CreationTimestamp
    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    /**
     * Timestamp da última atualização, atualizado automaticamente pelo Hibernate
     * toda vez que a entidade é modificada (UPDATE).
     */
    @UpdateTimestamp
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    // =====================================================================
    // MÉTODOS DE NEGÓCIO DA PRÓPRIA ENTIDADE
    // ---------------------------------------------------------------------
    // Colocar essas regras aqui (em vez de só no Service) é uma prática de
    // "Rich Domain Model": a entidade protege seus próprios invariantes.
    // O Service continua orquestrando o fluxo, mas a REGRA em si mora aqui.
    // =====================================================================

    /**
     * Verifica se o item está em ou abaixo do estoque mínimo.
     */
    public boolean isEstoqueMinimo() {
        return this.quantidadeEstoque <= this.quantidadeMinima;
    }

    /**
     * Verifica se o item está vencido (data de validade já passou).
     */
    public boolean isVencido() {
        return this.dataValidade.isBefore(LocalDate.now());
    }

    /**
     * Verifica se o item vence dentro dos próximos {@code dias} informados.
     */
    public boolean isProximoDaValidade(long dias) {
        LocalDate limite = LocalDate.now().plusDays(dias);
        return !this.dataValidade.isBefore(LocalDate.now()) && !this.dataValidade.isAfter(limite);
    }

    /**
     * Adiciona quantidade ao estoque (entrada de produto).
     * A validação de valor positivo é feita no DTO (Bean Validation) e no Service.
     */
    public void adicionarEstoque(int quantidade) {
        this.quantidadeEstoque += quantidade;
    }

    /**
     * Remove quantidade do estoque (saída de produto).
     * Lança exceção de negócio se não houver quantidade suficiente.
     * A exceção EstoqueInsuficienteException será criada na camada de Exception.
     */
    public void removerEstoque(int quantidade) {
        if (quantidade > this.quantidadeEstoque) {
            throw new IllegalStateException(
                "Quantidade insuficiente em estoque para o item '" + this.nome + "'. "
                + "Disponível: " + this.quantidadeEstoque + ", solicitado: " + quantidade
            );
            // Observação: na camada de Service, vamos capturar esse cenário ANTES de chamar
            // este método e lançar a exceção customizada EstoqueInsuficienteException,
            // que o GlobalExceptionHandler converte em HTTP 400/409 com uma mensagem clara.
        }
        this.quantidadeEstoque -= quantidade;
    }

}
