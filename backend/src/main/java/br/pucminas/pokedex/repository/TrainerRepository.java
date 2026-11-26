package br.pucminas.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.pokedex.model.Trainer;

// Acesso à coleção "trainers" do MongoDB (findAll, findById, save, deleteById... já vêm prontos)
public interface TrainerRepository extends MongoRepository<Trainer, Integer> {
}
