package com.pucminas.pokedex.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pucminas.pokedex.model.Pokemon;
import com.pucminas.pokedex.model.PokemonType;
import com.pucminas.pokedex.model.Trainer;
import com.pucminas.pokedex.repository.PokemonRepository;
import com.pucminas.pokedex.repository.TrainerRepository;
import com.pucminas.pokedex.repository.TypeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

/**
 * Na primeira execucao, importa os JSONs de resources/seed (gerados do Script_Pokedex.sql)
 * para o MongoDB. Cada colecao so e populada se estiver vazia.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final TypeRepository types;
    private final PokemonRepository pokemons;
    private final TrainerRepository trainers;
    private final ObjectMapper mapper;
    private final boolean habilitado;

    public DataSeeder(TypeRepository types, PokemonRepository pokemons, TrainerRepository trainers,
                      ObjectMapper mapper, @Value("${pokedex.seed.enabled:true}") boolean habilitado) {
        this.types = types;
        this.pokemons = pokemons;
        this.trainers = trainers;
        this.mapper = mapper;
        this.habilitado = habilitado;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!habilitado) {
            return;
        }
        importar("seed/types.json", types, new TypeReference<List<PokemonType>>() {});
        importar("seed/pokemons.json", pokemons, new TypeReference<List<Pokemon>>() {});
        importar("seed/trainers.json", trainers, new TypeReference<List<Trainer>>() {});
    }

    private <T> void importar(String arquivo, MongoRepository<T, Integer> repo,
                              TypeReference<List<T>> tipo) throws Exception {
        if (repo.count() > 0) {
            return;
        }
        try (InputStream in = new ClassPathResource(arquivo).getInputStream()) {
            List<T> docs = mapper.readValue(in, tipo);
            repo.saveAll(docs);
            log.info("Seed: {} documentos importados de {}", docs.size(), arquivo);
        }
    }
}
