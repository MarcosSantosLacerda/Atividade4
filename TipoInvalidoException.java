package com.pucminas.pokedex.exception;

public class TipoInvalidoException extends RuntimeException {
    public TipoInvalidoException(Integer id) {
        super("Tipo inexistente: " + id);
    }
}
