package com.hospitalstock.api.exception;

/**
 * Exceção lançada quando se tenta registrar uma SAÍDA de estoque com
 * quantidade maior do que a disponível para aquele medicamento.
 * <p>
 * É uma exceção de REGRA DE NEGÓCIO (diferente de "recurso não encontrado"),
 * por isso o GlobalExceptionHandler vai tratá-la com um status HTTP diferente:
 * 409 Conflict, que semanticamente representa "a requisição é válida, mas
 * conflita com o estado atual do recurso" (nesse caso, o estoque atual).
 */
public class EstoqueInsuficienteException extends RuntimeException {

    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }

    /**
     * Construtor de conveniência: monta a mensagem padrão a partir do nome
     * do medicamento, da quantidade disponível e da quantidade solicitada.
     */
    public EstoqueInsuficienteException(String nomeMedicamento, int quantidadeDisponivel, int quantidadeSolicitada) {
        super(String.format(
                "Estoque insuficiente para '%s'. Disponível: %d, solicitado: %d",
                nomeMedicamento, quantidadeDisponivel, quantidadeSolicitada
        ));
    }

}
