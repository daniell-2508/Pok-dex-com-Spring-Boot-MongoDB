package br.pucminas.pokedex.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// Documento da coleção "pokemons".
// Mesmo formato do antigo pokedex-data.json, para o React mudar o mínimo possível:
// { "id": 25, "name": "Pikachu", "stats": { "hp": 35, ... }, "types": [ { "id": 5, "name": "Electric" } ] }
@Document(collection = "pokemons")
public class Pokemon {

    @Id
    private Integer id;
    private String name;
    private Stats stats;
    private List<PokemonType> types = new ArrayList<>();

    public Pokemon() {
    }

    public Pokemon(Integer id, String name, Stats stats) {
        this.id = id;
        this.name = name;
        this.stats = stats;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Stats getStats() { return stats; }
    public void setStats(Stats stats) { this.stats = stats; }

    public List<PokemonType> getTypes() { return types; }
    public void setTypes(List<PokemonType> types) { this.types = types; }
}
