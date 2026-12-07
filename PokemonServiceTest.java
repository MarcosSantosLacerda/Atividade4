package com.pucminas.pokedex;

import com.pucminas.pokedex.exception.PokemonJaExisteException;
import com.pucminas.pokedex.exception.PokemonNaoEncontradoException;
import com.pucminas.pokedex.exception.TipoInvalidoException;
import com.pucminas.pokedex.model.Pokemon;
import com.pucminas.pokedex.model.Pokemon.Stats;
import com.pucminas.pokedex.model.Pokemon.TypeRef;
import com.pucminas.pokedex.model.PokemonType;
import com.pucminas.pokedex.model.Trainer;
import com.pucminas.pokedex.repository.PokemonRepository;
import com.pucminas.pokedex.repository.TrainerRepository;
import com.pucminas.pokedex.repository.TypeRepository;
import com.pucminas.pokedex.service.PokemonService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PokemonServiceTest {

    private final PokemonRepository repo = mock(PokemonRepository.class);
    private final TypeRepository types = mock(TypeRepository.class);
    private final TrainerRepository trainers = mock(TrainerRepository.class);
    private final PokemonService service = new PokemonService(repo, types, trainers);

    private Pokemon pokemon(Integer id, String nome, int tipoId, String tipoNome) {
        return new Pokemon(id, nome, new Stats(35, 55, 30, 50, 40, 90), List.of(new TypeRef(tipoId, tipoNome)));
    }

    @Test
    void criarSemIdGeraProximoIdEPreencheNomeDoTipo() {
        when(types.findById(5)).thenReturn(Optional.of(new PokemonType(5, "Electric")));
        when(repo.findTopByOrderByIdDesc()).thenReturn(Optional.of(pokemon(151, "Mew", 11, "Psychic")));
        when(repo.save(any(Pokemon.class))).thenAnswer(i -> i.getArgument(0));

        Pokemon salvo = service.criar(pokemon(null, "Novo", 5, null));

        assertEquals(152, salvo.id());
        assertEquals("Electric", salvo.types().get(0).name());
    }

    @Test
    void criarComIdExistenteLancaConflito() {
        when(types.findById(5)).thenReturn(Optional.of(new PokemonType(5, "Electric")));
        when(repo.existsById(25)).thenReturn(true);
        assertThrows(PokemonJaExisteException.class, () -> service.criar(pokemon(25, "Pikachu", 5, null)));
    }

    @Test
    void tipoInexistenteLancaErro() {
        when(types.findById(99)).thenReturn(Optional.empty());
        assertThrows(TipoInvalidoException.class, () -> service.criar(pokemon(null, "X", 99, null)));
    }

    @Test
    void atualizarInexistenteLancaNaoEncontrado() {
        when(repo.existsById(999)).thenReturn(false);
        assertThrows(PokemonNaoEncontradoException.class,
                () -> service.atualizar(999, pokemon(null, "X", 5, null)));
    }

    @Test
    void removerTiraPokemonDoTimeDosTreinadores() {
        when(repo.existsById(25)).thenReturn(true);
        when(trainers.findAll()).thenReturn(List.of(new Trainer(1, "Ash", 9, List.of(25, 3))));

        service.remover(25);

        verify(repo).deleteById(25);
        verify(trainers).save(new Trainer(1, "Ash", 9, List.of(3)));
    }

    @Test
    void listarFiltraPorNomeETipo() {
        when(repo.findAll(any(Sort.class))).thenReturn(List.of(
                pokemon(25, "Pikachu", 5, "Electric"),
                pokemon(4, "Charmander", 2, "Fire")));

        assertEquals(1, service.listar("pika", null).size());
        assertEquals(1, service.listar(null, "fire").size());
        assertEquals(2, service.listar(null, null).size());
    }
}
