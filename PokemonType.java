package com.pucminas.pokedex.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Documento da colecao "types" (tabela Types do SQL). */
@Document(collection = "types")
public record PokemonType(@Id Integer id, String name) {
}
