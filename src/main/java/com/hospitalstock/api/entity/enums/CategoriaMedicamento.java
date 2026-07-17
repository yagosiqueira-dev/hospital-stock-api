package com.hospitalstock.api.entity.enums;

/**
 * Representa as categorias possíveis de um item de estoque hospitalar.
 * <p>
 * Usar um enum em vez de uma String "solta" traz duas vantagens principais:
 * <ol>
 *     <li>Evita erros de digitação (ex: "Medicamento" vs "medicamento" vs "MEDICAMENTOS")</li>
 *     <li>Permite que o compilador (e o Swagger) já mostrem exatamente quais valores são aceitos</li>
 * </ol>
 * O Hibernate vai persistir este enum como String no banco (ver anotação
 * {@code @Enumerated(EnumType.STRING)} na entidade Medicamento), o que deixa
 * a coluna legível diretamente no banco de dados (em vez de salvar 0, 1, 2...).
 */
public enum CategoriaMedicamento {

    MEDICAMENTO,          // Ex: Dipirona, Amoxicilina, Insulina
    MATERIAL_CIRURGICO,   // Ex: Bisturi, fio de sutura, luvas estéreis
    MATERIAL_HOSPITALAR,  // Ex: Seringas, algodão, gaze, álcool
    EQUIPAMENTO_MEDICO    // Ex: Termômetro, oxímetro (itens não consumíveis, mas controlados em estoque)

}
