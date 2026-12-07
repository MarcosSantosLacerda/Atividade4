package com.pucminas.pokedex.repository;

import com.pucminas.pokedex.model.Trainer;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TrainerRepository extends MongoRepository<Trainer, Integer> {
}
