package br.pucminas.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.pokedex.model.Pokemon;

// Acesso à coleção "pokemons" do MongoDB (findAll, findById, save, deleteById... já vêm prontos)
public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {
}
