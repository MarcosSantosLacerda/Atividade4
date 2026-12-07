package com.pucminas.pokedex.exception;

public class PokemonNaoEncontradoException extends RuntimeException {
    public PokemonNaoEncontradoException(Integer id) {
        super("Pokemon nao encontrado com id " + id);
    }
}
