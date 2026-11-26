package br.pucminas.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.pokedex.model.PokemonType;

// Acesso à coleção "types" do MongoDB (findAll, findById, save, deleteById... já vêm prontos)
public interface PokemonTypeRepository extends MongoRepository<PokemonType, Integer> {
}
