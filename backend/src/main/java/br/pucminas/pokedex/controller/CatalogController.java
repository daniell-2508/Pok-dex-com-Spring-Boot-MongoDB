package br.pucminas.pokedex.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.service.CatalogService;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    // GET /api/types -> todos os tipos (filtro e formulário do React)
    @GetMapping("/types")
    public List<PokemonType> findAllTypes() {
        return service.findAllTypes();
    }

    // GET /api/trainers -> todos os treinadores (tela de treinadores do React)
    @GetMapping("/trainers")
    public List<Trainer> findAllTrainers() {
        return service.findAllTrainers();
    }
}
