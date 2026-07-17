package com.hospitalstock.api.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Representa o "formato padrão" de erro devolvido pela API sempre que
 * algo dá errado - seja um recurso não encontrado, uma validação falha,
 * ou um erro inesperado.
 * <p>
 * Padronizar isso é importante: quem for consumir esta API (front-end,
 * outro sistema, ou você mesmo testando no Postman) sabe SEMPRE o formato
 * que vai receber em caso de erro, independente de qual exceção ocorreu.
 * <p>
 * Exemplo de JSON gerado:
 * <pre>
 * {
 *   "timestamp": "2026-07-15T17:30:00",
 *   "status": 404,
 *   "erro": "Recurso não encontrado",
 *   "mensagem": "Medicamento com id 99 não encontrado",
 *   "caminho": "/medicamentos/99"
 * }
 * </pre>
 */
@JsonInclude(JsonInclude.Include.NON_NULL) // Omite do JSON os campos que estiverem nulos (ex: 'camposInvalidos' quando não é erro de validação)
public record ErrorResponse(

        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,

        /**
         * Preenchido apenas em erros de validação (Bean Validation),
         * mapeando cada campo inválido do DTO para sua respectiva mensagem de erro.
         * Ex: { "nome": "O nome do medicamento é obrigatório" }
         */
        Map<String, String> camposInvalidos

) {

    /**
     * Factory method para erros "simples" (sem detalhamento de campos),
     * como 404 e 409.
     */
    public static ErrorResponse of(int status, String erro, String mensagem, String caminho) {
        return new ErrorResponse(LocalDateTime.now(), status, erro, mensagem, caminho, null);
    }

    /**
     * Factory method para erros de validação (400), incluindo o mapa
     * de campo -> mensagem de erro.
     */
    public static ErrorResponse ofValidacao(String mensagem, String caminho, Map<String, String> camposInvalidos) {
        return new ErrorResponse(LocalDateTime.now(), 400, "Erro de validação", mensagem, caminho, camposInvalidos);
    }

}
