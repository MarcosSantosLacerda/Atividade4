package com.pucminas.pokedex.controller;

import com.pucminas.pokedex.model.Pokemon;
import com.pucminas.pokedex.service.PokemonService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService service;

    public PokemonController(PokemonService service) {
        this.service = service;
    }

    /** GET /api/pokemons?name=pika&type=Electric  (filtros opcionais) */
    @GetMapping
    public List<Pokemon> listar(@RequestParam(required = false) String name,
                                @RequestParam(required = false) String type) {
        return service.listar(name, type);
    }

    @GetMapping("/{id}")
    public Pokemon buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Pokemon> criar(@Valid @RequestBody Pokemon pokemon) {
        Pokemon salvo = service.criar(pokemon);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(salvo.id()).toUri();
        return ResponseEntity.created(local).body(salvo);
    }

    @PutMapping("/{id}")
    public Pokemon atualizar(@PathVariable Integer id, @Valid @RequestBody Pokemon pokemon) {
        return service.atualizar(id, pokemon);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Integer id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
