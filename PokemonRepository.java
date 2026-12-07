package com.pucminas.pokedex.repository;

import com.pucminas.pokedex.model.Pokemon;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {

    /** Pokemon com o maior id (usado para gerar o proximo id). */
    Optional<Pokemon> findTopByOrderByIdDesc();
}
