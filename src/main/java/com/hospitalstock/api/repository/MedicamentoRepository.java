package com.hospitalstock.api.repository;

import com.hospitalstock.api.entity.Medicamento;
import com.hospitalstock.api.entity.enums.CategoriaMedicamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository (camada de acesso a dados) para a entidade Medicamento.
 * <p>
 * Ao estender {@code JpaRepository<Medicamento, Long>}, já ganhamos "de graça"
 * uma implementação completa para as operações básicas de CRUD, SEM escrever
 * nenhuma linha de código de implementação:
 * <ul>
 *     <li>{@code save(Medicamento)}      - insere ou atualiza</li>
 *     <li>{@code findById(Long)}         - busca por ID</li>
 *     <li>{@code findAll()}              - lista tudo</li>
 *     <li>{@code deleteById(Long)}       - remove por ID</li>
 *     <li>{@code count()}, {@code existsById()}, paginação, ordenação, etc.</li>
 * </ul>
 * O Spring Data JPA gera a implementação real desta interface em tempo de
 * execução (usando um Proxy dinâmico) — por isso não existe (e não precisa
 * existir) uma classe "MedicamentoRepositoryImpl".
 */
public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {

    // =====================================================================
    // QUERY METHODS
    // ---------------------------------------------------------------------
    // O Spring Data JPA interpreta o NOME do método e monta o SQL sozinho.
    // Não escrevemos nenhuma implementação aqui - só a assinatura.
    // =====================================================================

    /**
     * Busca medicamentos cujo nome CONTENHA o texto informado, ignorando maiúsculas/minúsculas.
     * Gera algo equivalente a: SELECT * FROM medicamentos WHERE UPPER(nome) LIKE UPPER('%texto%')
     * <p>
     * Exemplo de uso: buscar "dipir" encontra "Dipirona Sódica", "Dipirona Monoidratada", etc.
     */
    List<Medicamento> findByNomeContainingIgnoreCase(String nome);

    /**
     * Busca todos os medicamentos de uma determinada categoria.
     * Gera: SELECT * FROM medicamentos WHERE categoria = ?
     */
    List<Medicamento> findByCategoria(CategoriaMedicamento categoria);

    /**
     * Busca medicamentos por número de lote (busca exata).
     * Gera: SELECT * FROM medicamentos WHERE lote = ?
     * <p>
     * Retorna uma List (e não um único objeto) porque, na prática, o mesmo
     * lote pode aparecer em mais de um item cadastrado.
     */
    List<Medicamento> findByLote(String lote);

    /**
     * Busca medicamentos com validade dentro de um intervalo de datas.
     * Gera: SELECT * FROM medicamentos WHERE data_validade BETWEEN ? AND ?
     * <p>
     * Usado para a funcionalidade "próximos da validade": passamos
     * (hoje, hoje + N dias) como parâmetros no Service.
     */
    List<Medicamento> findByDataValidadeBetween(LocalDate inicio, LocalDate fim);

    /**
     * Busca medicamentos já vencidos (data de validade anterior a hoje).
     * Gera: SELECT * FROM medicamentos WHERE data_validade < ?
     */
    List<Medicamento> findByDataValidadeBefore(LocalDate data);

    /**
     * Verifica se já existe algum item cadastrado com o lote informado.
     * Retorna apenas true/false — mais eficiente que buscar a lista inteira
     * quando só queremos checar existência (o Spring gera um SELECT COUNT ou EXISTS).
     */
    boolean existsByLote(String lote);

    // =====================================================================
    // QUERIES CUSTOMIZADAS (JPQL)
    // ---------------------------------------------------------------------
    // Quando a lógica é complexa demais para o Spring Data "adivinhar" pelo
    // nome do método (ex: comparar duas colunas da MESMA entidade entre si),
    // escrevemos a query manualmente usando JPQL (Java Persistence Query
    // Language) - muito parecida com SQL, mas trabalha com o nome da ENTIDADE
    // e dos seus ATRIBUTOS (Medicamento, quantidadeEstoque), não com nomes de
    // tabelas/colunas do banco.
    // =====================================================================

    /**
     * Retorna todos os itens cuja quantidade em estoque esteja ABAIXO ou IGUAL
     * à quantidade mínima definida para aquele item — ou seja, itens que
     * precisam de reposição urgente.
     * <p>
     * Não dá para gerar isso só pelo nome do método porque estamos comparando
     * dois CAMPOS da própria entidade entre si (quantidadeEstoque <= quantidadeMinima),
     * e não um campo com um valor fixo vindo de fora.
     */
    @Query("SELECT m FROM Medicamento m WHERE m.quantidadeEstoque <= m.quantidadeMinima")
    List<Medicamento> findItensComEstoqueMinimo();

    /**
     * Busca combinada e opcional por nome, categoria e/ou lote — útil para um
     * endpoint de busca "avançada" onde o usuário pode preencher só alguns dos filtros.
     * <p>
     * O truque aqui é o uso de {@code :parametro IS NULL OR campo = :parametro}:
     * se o parâmetro vier nulo, a condição inteira é ignorada (vira sempre "true"
     * por causa do OR); se vier preenchido, filtra normalmente.
     * {@code @Param} conecta o nome do parâmetro na query com o parâmetro do método Java.
     */
    @Query("""
            SELECT m FROM Medicamento m
            WHERE (:nome IS NULL OR UPPER(m.nome) LIKE UPPER(CONCAT('%', :nome, '%')))
            AND (:categoria IS NULL OR m.categoria = :categoria)
            AND (:lote IS NULL OR m.lote = :lote)
            """)
    List<Medicamento> buscarComFiltros(
            @Param("nome") String nome,
            @Param("categoria") CategoriaMedicamento categoria,
            @Param("lote") String lote
    );

}
