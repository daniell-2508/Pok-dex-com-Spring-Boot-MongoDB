package br.pucminas.pokedex.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Stats;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.repository.PokemonRepository;
import br.pucminas.pokedex.repository.PokemonTypeRepository;
import br.pucminas.pokedex.repository.TrainerRepository;

// Regras de negócio dos Pokémon (o Controller só recebe a requisição e chama aqui)
@Service
public class PokemonService {

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public PokemonService(PokemonRepository pokemonRepository,
                          PokemonTypeRepository typeRepository,
                          TrainerRepository trainerRepository) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    public List<Pokemon> findAll() {
        return pokemonRepository.findAll(Sort.by("id"));
    }

    public Pokemon findById(Integer id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pokémon " + id + " não encontrado"));
    }

    // POST: se não vier ID, usa o próximo número livre (maior ID + 1)
    public Pokemon create(Pokemon pokemon) {
        if (pokemon.getId() == null) {
            pokemon.setId(nextId());
        } else if (pokemonRepository.existsById(pokemon.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um Pokémon com o ID " + pokemon.getId());
        }
        validate(pokemon);
        return pokemonRepository.save(pokemon);
    }

    // PUT: substitui os dados do Pokémon (o ID da URL é o que vale)
    public Pokemon update(Integer id, Pokemon pokemon) {
        findById(id); // dá 404 se não existir
        pokemon.setId(id);
        validate(pokemon);
        return pokemonRepository.save(pokemon);
    }

    // DELETE: remove o Pokémon e tira ele da lista dos treinadores
    public void delete(Integer id) {
        findById(id);
        pokemonRepository.deleteById(id);

        List<Trainer> trainers = trainerRepository.findAll();
        for (Trainer trainer : trainers) {
            if (trainer.getPokemonIds().contains(id)) {
                trainer.getPokemonIds().removeIf(pokemonId -> pokemonId.equals(id));
                trainerRepository.save(trainer);
            }
        }
    }

    private Integer nextId() {
        List<Pokemon> all = pokemonRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        if (all.isEmpty()) {
            return 1;
        }
        return all.get(0).getId() + 1;
    }

    // Confere nome, atributos e tipos antes de salvar
    private void validate(Pokemon pokemon) {
        if (pokemon.getName() == null || pokemon.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome é obrigatório");
        }
        pokemon.setName(pokemon.getName().trim());

        if (pokemon.getId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O ID deve ser maior que zero");
        }

        Stats stats = pokemon.getStats();
        if (stats == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Os atributos (stats) são obrigatórios");
        }
        int[] values = { stats.getHp(), stats.getAttack(), stats.getDefense(),
                stats.getSpecialAttack(), stats.getSpecialDefense(), stats.getSpeed() };
        for (int value : values) {
            if (value < 1 || value > 255) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Cada atributo deve estar entre 1 e 255");
            }
        }

        // Aceita os tipos pelo ID e completa o nome com o que está na coleção "types"
        List<PokemonType> resolved = new ArrayList<>();
        if (pokemon.getTypes() != null) {
            for (PokemonType type : pokemon.getTypes()) {
                if (type == null || type.getId() == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Todo tipo precisa de um ID");
                }
                PokemonType found = typeRepository.findById(type.getId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST, "Tipo " + type.getId() + " não existe"));
                resolved.add(found);
            }
        }
        if (resolved.size() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Um Pokémon pode ter no máximo 2 tipos");
        }
        pokemon.setTypes(resolved);
    }
}
