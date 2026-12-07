package com.pucminas.pokedex.exception;

public class TreinadorNaoEncontradoException extends RuntimeException {
    public TreinadorNaoEncontradoException(Integer id) {
        super("Treinador nao encontrado com id " + id);
    }
}
