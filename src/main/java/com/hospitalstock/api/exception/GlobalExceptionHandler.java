package com.hospitalstock.api.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Classe central de tratamento de exceções da API inteira.
 * <p>
 * A anotação {@code @RestControllerAdvice} faz o Spring "escutar" TODAS
 * as exceções lançadas em QUALQUER Controller da aplicação e direcioná-las
 * para o método {@code @ExceptionHandler} correspondente aqui dentro.
 * <p>
 * Vantagem enorme: nenhum Controller precisa de try/catch. Eles simplesmente
 * lançam a exceção (ou deixam ela subir naturalmente, ex: vinda do Service),
 * e este handler cuida de transformar isso numa resposta HTTP JSON padronizada,
 * usando o formato definido em {@link ErrorResponse}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // =====================================================================
    // 404 - RECURSO NÃO ENCONTRADO
    // =====================================================================
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {

        ErrorResponse erro = ErrorResponse.of(
                HttpStatus.NOT_FOUND.value(),
                "Recurso não encontrado",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    // =====================================================================
    // 409 - CONFLITO (ex: estoque insuficiente para a saída solicitada)
    // =====================================================================
    @ExceptionHandler(EstoqueInsuficienteException.class)
    public ResponseEntity<ErrorResponse> handleEstoqueInsuficiente(
            EstoqueInsuficienteException ex, HttpServletRequest request) {

        ErrorResponse erro = ErrorResponse.of(
                HttpStatus.CONFLICT.value(),
                "Conflito de estoque",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    // =====================================================================
    // 400 - ERRO DE VALIDAÇÃO (Bean Validation dos DTOs, via @Valid)
    // ---------------------------------------------------------------------
    // Disparado automaticamente pelo Spring quando um campo anotado com
    // @NotBlank, @NotNull, @Positive, etc. (nos nossos DTOs de Request)
    // falha na validação, ANTES mesmo do método do Controller ser executado.
    // =====================================================================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        // Monta um mapa "nomeDoCampo -> mensagem de erro", extraindo cada
        // erro de validação que o Spring acumulou durante a checagem do DTO.
        Map<String, String> camposInvalidos = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            camposInvalidos.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ErrorResponse erro = ErrorResponse.ofValidacao(
                "Um ou mais campos são inválidos. Verifique 'camposInvalidos'.",
                request.getRequestURI(),
                camposInvalidos
        );
        return ResponseEntity.badRequest().body(erro);
    }

    // =====================================================================
    // 400 - ARGUMENTO ILEGAL (ex: regra de negócio simples violada,
    // lançada manualmente com IllegalArgumentException/IllegalStateException)
    // =====================================================================
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            RuntimeException ex, HttpServletRequest request) {

        ErrorResponse erro = ErrorResponse.of(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(erro);
    }

    // =====================================================================
    // 500 - QUALQUER OUTRA EXCEÇÃO NÃO PREVISTA
    // ---------------------------------------------------------------------
    // Última linha de defesa: captura QUALQUER Exception que não tenha
    // sido tratada pelos handlers acima, evitando que o Spring devolva
    // um HTML de erro genérico e feio para o cliente. Por segurança, NÃO
    // expomos a mensagem/stack trace real da exceção interna ao cliente.
    // =====================================================================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        ErrorResponse erro = ErrorResponse.of(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Erro interno do servidor",
                "Ocorreu um erro inesperado. Tente novamente ou contate o suporte.",
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
    }

}
