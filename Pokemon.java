package com.pucminas.pokedex.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * Documento da colecao "pokemons". Os atributos ficam agrupados em "stats" e os tipos
 * ficam embutidos no proprio documento (no lugar da tabela Rel_Pokemon_Type do SQL).
 * Esse e o mesmo formato que o frontend React da Atividade 03 ja consome.
 */
@Document(collection = "pokemons")
public record Pokemon(
        @Id Integer id,
        @NotBlank(message = "name e obrigatorio") String name,
        @NotNull(message = "stats e obrigatorio") @Valid Stats stats,
        @NotNull(message = "types e obrigatorio (pode ser lista vazia)") List<@Valid TypeRef> types) {

    public Pokemon comId(Integer novoId) {
        return new Pokemon(novoId, name, stats, types);
    }

    public Pokemon comTipos(List<TypeRef> novosTipos) {
        return new Pokemon(id, name, stats, novosTipos);
    }

    public record Stats(
            @NotNull @Min(value = 1, message = "hp deve estar entre 1 e 255") @Max(255) Integer hp,
            @NotNull @Min(value = 1, message = "attack deve estar entre 1 e 255") @Max(255) Integer attack,
            @NotNull @Min(value = 1, message = "defense deve estar entre 1 e 255") @Max(255) Integer defense,
            @NotNull @Min(value = 1, message = "specialAttack deve estar entre 1 e 255") @Max(255) Integer specialAttack,
            @NotNull @Min(value = 1, message = "specialDefense deve estar entre 1 e 255") @Max(255) Integer specialDefense,
            @NotNull @Min(value = 1, message = "speed deve estar entre 1 e 255") @Max(255) Integer speed) {
    }

    /** Tipo embutido no Pokemon. No cadastro basta enviar o id; o nome e preenchido pelo servidor. */
    public record TypeRef(
            @NotNull(message = "cada tipo precisa de um id") Integer id,
            String name) {
    }
}
