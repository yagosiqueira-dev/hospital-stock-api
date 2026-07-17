package com.hospitalstock.api.entity.enums;

/**
 * Representa o tipo de movimentação de estoque de um item.
 * Usado no DTO de movimentação para indicar se a operação é uma
 * ENTRADA (chegada de novos produtos) ou SAÍDA (consumo/uso do item).
 */
public enum MovimentoTipo {
    ENTRADA,
    SAIDA
}
