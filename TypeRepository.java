package com.pucminas.pokedex.repository;

import com.pucminas.pokedex.model.PokemonType;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TypeRepository extends MongoRepository<PokemonType, Integer> {
}
