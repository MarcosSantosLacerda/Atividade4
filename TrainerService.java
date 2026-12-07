package com.pucminas.pokedex.service;

import com.pucminas.pokedex.exception.TreinadorNaoEncontradoException;
import com.pucminas.pokedex.model.Trainer;
import com.pucminas.pokedex.repository.TrainerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrainerService {

    private final TrainerRepository repository;

    public TrainerService(TrainerRepository repository) {
        this.repository = repository;
    }

    public List<Trainer> listar() {
        return repository.findAll(Sort.by("id"));
    }

    public Trainer buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new TreinadorNaoEncontradoException(id));
    }
}
