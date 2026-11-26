package br.pucminas.pokedex.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.service.PokemonService;

@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService service;

    public PokemonController(PokemonService service) {
        this.service = service;
    }

    // GET /api/pokemons -> lista todos
    @GetMapping
    public List<Pokemon> findAll() {
        return service.findAll();
    }

    // GET /api/pokemons/{id} -> busca um pelo ID
    @GetMapping("/{id}")
    public Pokemon findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/pokemons -> cadastra
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pokemon create(@RequestBody Pokemon pokemon) {
        return service.create(pokemon);
    }

    // PUT /api/pokemons/{id} -> atualiza
    @PutMapping("/{id}")
    public Pokemon update(@PathVariable Integer id, @RequestBody Pokemon pokemon) {
        return service.update(id, pokemon);
    }

    // DELETE /api/pokemons/{id} -> remove
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
