package com.pucminas.pokedex.exception;

public class PokemonJaExisteException extends RuntimeException {
    public PokemonJaExisteException(Integer id) {
        super("Ja existe um Pokemon com id " + id);
    }
}
