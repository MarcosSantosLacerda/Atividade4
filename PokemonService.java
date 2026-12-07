package com.pucminas.pokedex.service;

import com.pucminas.pokedex.exception.PokemonJaExisteException;
import com.pucminas.pokedex.exception.PokemonNaoEncontradoException;
import com.pucminas.pokedex.exception.TipoInvalidoException;
import com.pucminas.pokedex.model.Pokemon;
import com.pucminas.pokedex.model.Pokemon.TypeRef;
import com.pucminas.pokedex.model.Trainer;
import com.pucminas.pokedex.repository.PokemonRepository;
import com.pucminas.pokedex.repository.TrainerRepository;
import com.pucminas.pokedex.repository.TypeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PokemonService {

    private final PokemonRepository repository;
    private final TypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public PokemonService(PokemonRepository repository, TypeRepository typeRepository,
                          TrainerRepository trainerRepository) {
        this.repository = repository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    /** Lista todos, com filtros opcionais por nome (contem) e tipo (nome do tipo, sem diferenciar maiusculas). */
    public List<Pokemon> listar(String nome, String tipo) {
        return repository.findAll(Sort.by("id")).stream()
                .filter(p -> nome == null || nome.isBlank()
                        || p.name().toLowerCase().contains(nome.trim().toLowerCase()))
                .filter(p -> tipo == null || tipo.isBlank()
                        || p.types().stream().anyMatch(t -> tipo.trim().equalsIgnoreCase(t.name())))
                .toList();
    }

    public Pokemon buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new PokemonNaoEncontradoException(id));
    }

    public Pokemon criar(Pokemon pokemon) {
        Pokemon comTipos = resolverTipos(pokemon);
        if (comTipos.id() == null) {
            int proximo = repository.findTopByOrderByIdDesc().map(p -> p.id() + 1).orElse(1);
            return repository.save(comTipos.comId(proximo));
        }
        if (repository.existsById(comTipos.id())) {
            throw new PokemonJaExisteException(comTipos.id());
        }
        return repository.save(comTipos);
    }

    public Pokemon atualizar(Integer id, Pokemon pokemon) {
        if (!repository.existsById(id)) {
            throw new PokemonNaoEncontradoException(id);
        }
        return repository.save(resolverTipos(pokemon).comId(id));
    }

    /** Remove o Pokemon e tambem o tira do time dos treinadores que o possuem. */
    public void remover(Integer id) {
        if (!repository.existsById(id)) {
            throw new PokemonNaoEncontradoException(id);
        }
        repository.deleteById(id);
        for (Trainer t : trainerRepository.findAll()) {
            if (t.pokemonIds() != null && t.pokemonIds().contains(id)) {
                List<Integer> novoTime = t.pokemonIds().stream().filter(p -> !p.equals(id)).toList();
                trainerRepository.save(new Trainer(t.id(), t.name(), t.badges(), novoTime));
            }
        }
    }

    /** Confere cada tipo na colecao "types" e preenche o nome oficial (o cliente so precisa enviar o id). */
    private Pokemon resolverTipos(Pokemon pokemon) {
        List<TypeRef> tipos = pokemon.types().stream()
                .map(t -> typeRepository.findById(t.id())
                        .map(tipo -> new TypeRef(tipo.id(), tipo.name()))
                        .orElseThrow(() -> new TipoInvalidoException(t.id())))
                .toList();
        return pokemon.comTipos(tipos);
    }
}
