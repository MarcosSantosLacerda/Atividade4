package com.pucminas.pokedex.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * Documento da colecao "trainers". O time fica em pokemonIds (pode repetir ids,
 * como os 3 Venonat do Koga), no lugar da tabela Rel_Trainer_Pokemon do SQL.
 */
@Document(collection = "trainers")
public record Trainer(@Id Integer id, String name, Integer badges, List<Integer> pokemonIds) {
}
