package com.hospitalstock.api.exception;

/**
 * Exceção lançada sempre que um recurso solicitado (por exemplo, um
 * Medicamento buscado por ID) não é encontrado no banco de dados.
 * <p>
 * Estende {@code RuntimeException} (não uma exceção "checked") para não
 * obrigar todo método que a lança a declarar "throws" ou usar try/catch -
 * é uma prática comum e recomendada no ecossistema Spring, já que o
 * GlobalExceptionHandler cuida da conversão para uma resposta HTTP.
 * <p>
 * O GlobalExceptionHandler vai capturar esta exceção e devolver
 * HTTP 404 Not Found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String mensagem) {
        super(mensagem);
    }

    /**
     * Construtor de conveniência: monta automaticamente uma mensagem padrão
     * a partir do nome do recurso, do nome do campo de busca e do valor buscado.
     * <p>
     * Exemplo de uso: {@code new ResourceNotFoundException("Medicamento", "id", 99L)}
     * gera a mensagem: "Medicamento não encontrado com id: 99"
     */
    public ResourceNotFoundException(String recurso, String campo, Object valor) {
        super(String.format("%s não encontrado com %s: %s", recurso, campo, valor));
    }

}
