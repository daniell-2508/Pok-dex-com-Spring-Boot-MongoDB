package br.pucminas.pokedex.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.repository.PokemonTypeRepository;
import br.pucminas.pokedex.repository.TrainerRepository;

// Dados de apoio da Pokédex: tipos (para o filtro/formulário) e treinadores (tela de treinadores)
@Service
public class CatalogService {

    private final PokemonTypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public CatalogService(PokemonTypeRepository typeRepository, TrainerRepository trainerRepository) {
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    public List<PokemonType> findAllTypes() {
        return typeRepository.findAll(Sort.by("id"));
    }

    public List<Trainer> findAllTrainers() {
        return trainerRepository.findAll(Sort.by("id"));
    }
}
