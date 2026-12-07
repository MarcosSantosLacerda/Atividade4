package com.pucminas.pokedex.controller;

import com.pucminas.pokedex.model.Trainer;
import com.pucminas.pokedex.service.TrainerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trainers")
public class TrainerController {

    private final TrainerService service;

    public TrainerController(TrainerService service) {
        this.service = service;
    }

    @GetMapping
    public List<Trainer> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Trainer buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }
}
