package com.hospitalstock.api.config;

import com.hospitalstock.api.entity.Medicamento;
import com.hospitalstock.api.entity.enums.CategoriaMedicamento;
import com.hospitalstock.api.repository.MedicamentoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Popula o banco de dados com registros iniciais assim que a aplicação sobe,
 * facilitando os testes manuais (Swagger/Postman) sem precisar cadastrar
 * nada na mão antes de explorar a API.
 * <p>
 * A interface {@code CommandLineRunner} expõe um único método, {@code run()},
 * que o Spring Boot executa automaticamente UMA VEZ, logo depois que todo o
 * contexto da aplicação termina de subir (todos os beans já criados, conexão
 * com o banco já disponível).
 * <p>
 * {@code @Component} registra esta classe como um bean gerenciado pelo Spring,
 * que a reconhece automaticamente como um "runner" a ser executado na
 * inicialização (não precisa registrar em nenhum outro lugar).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final MedicamentoRepository repository;

    public DataSeeder(MedicamentoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        // Proteção importante: só insere os dados de exemplo se o banco
        // estiver vazio. Sem essa checagem, toda vez que você reiniciasse
        // a aplicação (ex: durante o desenvolvimento), os mesmos registros
        // seriam duplicados repetidamente.
        if (repository.count() > 0) {
            System.out.println(">> DataSeeder: banco já populado, inserção de dados iniciais ignorada.");
            return;
        }

        LocalDate hoje = LocalDate.now();

        repository.save(Medicamento.builder()
                .nome("Dipirona Sódica 500mg")
                .categoria(CategoriaMedicamento.MEDICAMENTO)
                .lote("LT-2026-001")
                .quantidadeEstoque(150)
                .quantidadeMinima(30)
                .unidadeMedida("caixa")
                .dataValidade(hoje.plusMonths(18)) // estoque normal, validade tranquila
                .fabricante("EMS")
                .descricao("Analgésico e antitérmico de uso hospitalar")
                .build());

        repository.save(Medicamento.builder()
                .nome("Amoxicilina 500mg")
                .categoria(CategoriaMedicamento.MEDICAMENTO)
                .lote("LT-2026-002")
                .quantidadeEstoque(8) // <- ABAIXO do mínimo, dispara alerta de estoque mínimo
                .quantidadeMinima(20)
                .unidadeMedida("caixa")
                .dataValidade(hoje.plusMonths(12))
                .fabricante("Medley")
                .descricao("Antibiótico de amplo espectro")
                .build());

        repository.save(Medicamento.builder()
                .nome("Soro Fisiológico 0,9% 500ml")
                .categoria(CategoriaMedicamento.MATERIAL_HOSPITALAR)
                .lote("LT-2026-003")
                .quantidadeEstoque(200)
                .quantidadeMinima(50)
                .unidadeMedida("frasco")
                .dataValidade(hoje.plusDays(15)) // <- PRÓXIMO da validade (dentro de 30 dias)
                .fabricante("Fresenius Kabi")
                .descricao("Solução para hidratação e diluição de medicamentos")
                .build());

        repository.save(Medicamento.builder()
                .nome("Luvas Cirúrgicas Estéreis Nº 7,5")
                .categoria(CategoriaMedicamento.MATERIAL_CIRURGICO)
                .lote("LT-2026-004")
                .quantidadeEstoque(500)
                .quantidadeMinima(100)
                .unidadeMedida("par")
                .dataValidade(hoje.plusYears(2))
                .fabricante("Supermax")
                .descricao("Luvas de látex estéreis para procedimentos cirúrgicos")
                .build());

        repository.save(Medicamento.builder()
                .nome("Fio de Sutura Náilon 4-0")
                .categoria(CategoriaMedicamento.MATERIAL_CIRURGICO)
                .lote("LT-2025-099")
                .quantidadeEstoque(45)
                .quantidadeMinima(50) // <- ABAIXO do mínimo
                .unidadeMedida("unidade")
                .dataValidade(hoje.minusDays(10)) // <- VENCIDO (10 dias atrás)
                .fabricante("Ethicon")
                .descricao("Fio de sutura monofilamento não absorvível")
                .build());

        repository.save(Medicamento.builder()
                .nome("Insulina NPH 100UI/ml")
                .categoria(CategoriaMedicamento.MEDICAMENTO)
                .lote("LT-2026-005")
                .quantidadeEstoque(60)
                .quantidadeMinima(15)
                .unidadeMedida("frasco")
                .dataValidade(hoje.plusDays(25)) // <- PRÓXIMO da validade
                .fabricante("Novo Nordisk")
                .descricao("Insulina de ação intermediária para controle glicêmico")
                .build());

        repository.save(Medicamento.builder()
                .nome("Álcool Etílico 70% 1L")
                .categoria(CategoriaMedicamento.MATERIAL_HOSPITALAR)
                .lote("LT-2026-006")
                .quantidadeEstoque(300)
                .quantidadeMinima(80)
                .unidadeMedida("frasco")
                .dataValidade(hoje.plusYears(1))
                .fabricante("Rioquímica")
                .descricao("Antisséptico para higienização de superfícies e mãos")
                .build());

        repository.save(Medicamento.builder()
                .nome("Oxímetro de Pulso Portátil")
                .categoria(CategoriaMedicamento.EQUIPAMENTO_MEDICO)
                .lote("LT-2026-007")
                .quantidadeEstoque(12)
                .quantidadeMinima(5)
                .unidadeMedida("unidade")
                .dataValidade(hoje.plusYears(5)) // equipamento: validade longa (ex: calibração/garantia)
                .fabricante("G-Tech")
                .descricao("Equipamento para medição de saturação de oxigênio no sangue")
                .build());

        repository.save(Medicamento.builder()
                .nome("Seringa Descartável 10ml")
                .categoria(CategoriaMedicamento.MATERIAL_HOSPITALAR)
                .lote("LT-2026-008")
                .quantidadeEstoque(3) // <- ABAIXO do mínimo (crítico)
                .quantidadeMinima(100)
                .unidadeMedida("unidade")
                .dataValidade(hoje.plusYears(3))
                .fabricante("BD")
                .descricao("Seringa estéril descartável de uso único")
                .build());

        repository.save(Medicamento.builder()
                .nome("Paracetamol 750mg")
                .categoria(CategoriaMedicamento.MEDICAMENTO)
                .lote("LT-2025-088")
                .quantidadeEstoque(90)
                .quantidadeMinima(20)
                .unidadeMedida("caixa")
                .dataValidade(hoje.minusDays(3)) // <- VENCIDO recentemente
                .fabricante("EMS")
                .descricao("Analgésico e antitérmico")
                .build());

        System.out.println(">> DataSeeder: 10 itens de exemplo inseridos com sucesso no banco de dados.");
    }

}
