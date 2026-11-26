package br.pucminas.pokedex.config;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Stats;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.repository.PokemonRepository;
import br.pucminas.pokedex.repository.PokemonTypeRepository;
import br.pucminas.pokedex.repository.TrainerRepository;

/*
 * Popula o MongoDB usando o Script_Pokedex.sql do professor como fonte de dados.
 *
 * Roda uma vez quando a API sobe: se a coleção "pokemons" estiver vazia, lê os INSERTs do script
 * e transforma as 5 tabelas relacionais em 3 coleções de documentos:
 *
 *   Pokemon + Rel_Pokemon_Type + Types  ->  pokemons  (tipos embutidos em cada Pokémon)
 *   Types                               ->  types
 *   Trainers + Rel_Trainer_Pokemon      ->  trainers  (lista de IDs dos Pokémon)
 *
 * Se o banco já tiver dados, não faz nada (assim os cadastros/edições não são apagados).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    // INSERT INTO Tabela (colunas) VALUES (...), (...);
    private static final Pattern INSERT = Pattern.compile(
            "INSERT INTO\\s+(\\w+)\\s*\\([^)]*\\)\\s*VALUES(.*?);", Pattern.DOTALL);
    // Cada linha de valores: (1, 'Bulbasaur', 45, ...)
    private static final Pattern ROW = Pattern.compile("\\(([^()]*)\\)");

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public DataSeeder(PokemonRepository pokemonRepository,
                      PokemonTypeRepository typeRepository,
                      TrainerRepository trainerRepository) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (pokemonRepository.count() > 0) {
            log.info("MongoDB já possui Pokémon, carga do Script_Pokedex.sql ignorada.");
            return;
        }

        ClassPathResource script = new ClassPathResource("data/Script_Pokedex.sql");
        String sql = new String(script.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, List<List<String>>> tables = parseInserts(sql);

        // Types
        Map<Integer, PokemonType> typesById = new HashMap<>();
        List<PokemonType> types = new ArrayList<>();
        for (List<String> row : tables.get("Types")) {
            PokemonType type = new PokemonType(toInt(row.get(0)), row.get(1));
            typesById.put(type.getId(), type);
            types.add(type);
        }

        // Pokemon
        Map<Integer, Pokemon> pokemonById = new HashMap<>();
        List<Pokemon> pokemons = new ArrayList<>();
        for (List<String> row : tables.get("Pokemon")) {
            Stats stats = new Stats(toInt(row.get(2)), toInt(row.get(3)), toInt(row.get(4)),
                    toInt(row.get(5)), toInt(row.get(6)), toInt(row.get(7)));
            Pokemon pokemon = new Pokemon(toInt(row.get(0)), row.get(1), stats);
            pokemonById.put(pokemon.getId(), pokemon);
            pokemons.add(pokemon);
        }

        // Rel_Pokemon_Type -> tipos embutidos no Pokémon
        for (List<String> row : tables.get("Rel_Pokemon_Type")) {
            Pokemon pokemon = pokemonById.get(toInt(row.get(0)));
            PokemonType type = typesById.get(toInt(row.get(1)));
            if (pokemon != null && type != null) {
                pokemon.getTypes().add(type);
            }
        }

        // Trainers
        Map<Integer, Trainer> trainerById = new HashMap<>();
        List<Trainer> trainers = new ArrayList<>();
        for (List<String> row : tables.get("Trainers")) {
            Trainer trainer = new Trainer(toInt(row.get(0)), row.get(1), toInt(row.get(2)));
            trainerById.put(trainer.getId(), trainer);
            trainers.add(trainer);
        }

        // Rel_Trainer_Pokemon -> lista de IDs no treinador
        for (List<String> row : tables.get("Rel_Trainer_Pokemon")) {
            Trainer trainer = trainerById.get(toInt(row.get(0)));
            if (trainer != null) {
                trainer.getPokemonIds().add(toInt(row.get(1)));
            }
        }

        typeRepository.deleteAll();
        trainerRepository.deleteAll();
        typeRepository.saveAll(types);
        pokemonRepository.saveAll(pokemons);
        trainerRepository.saveAll(trainers);

        log.info("Carga do Script_Pokedex.sql concluída: {} Pokémon, {} tipos, {} treinadores.",
                pokemons.size(), types.size(), trainers.size());
    }

    // Lê todos os INSERTs do script: nome da tabela -> lista de linhas (cada linha = lista de valores)
    private Map<String, List<List<String>>> parseInserts(String sql) {
        Map<String, List<List<String>>> tables = new HashMap<>();
        Matcher insert = INSERT.matcher(sql);
        while (insert.find()) {
            String table = insert.group(1);
            List<List<String>> rows = tables.computeIfAbsent(table, key -> new ArrayList<>());
            Matcher row = ROW.matcher(insert.group(2));
            while (row.find()) {
                rows.add(splitValues(row.group(1)));
            }
        }
        return tables;
    }

    // "83, 'Farfetch''d', 52" -> ["83", "Farfetch'd", "52"]
    private List<String> splitValues(String rowText) {
        List<String> values = new ArrayList<>();
        for (String part : rowText.split(",")) {
            String value = part.trim();
            if (value.startsWith("'") && value.endsWith("'")) {
                value = value.substring(1, value.length() - 1).replace("''", "'");
            }
            values.add(value);
        }
        return values;
    }

    private int toInt(String value) {
        return Integer.parseInt(value.trim());
    }
}
