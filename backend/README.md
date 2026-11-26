# Backend — Pokédex API (Spring Boot + MongoDB)

API REST da Atividade 04. Substitui o antigo `pokedex-data.json` da Atividade 03.

```text
React + Vite  →  Spring Boot REST API (porta 8080)  →  MongoDB (Atlas)
```

## Tecnologias

Java 21+, Spring Boot 3.5, Spring Web, Spring Data MongoDB, Maven.

## Organização

```text
backend/src/main/java/br/pucminas/pokedex/
├── model/        # Pokemon, Stats, PokemonType, Trainer (documentos do MongoDB)
├── repository/   # PokemonRepository, PokemonTypeRepository, TrainerRepository (MongoRepository)
├── service/      # PokemonService (regras do CRUD), CatalogService (tipos e treinadores)
├── controller/   # PokemonController (/api/pokemons), CatalogController (/api/types, /api/trainers)
└── config/       # DataSeeder (carga do Script_Pokedex.sql), CorsConfig (libera o React)
backend/src/main/resources/
├── application.properties
└── data/Script_Pokedex.sql
```

## MongoDB e o Script_Pokedex.sql

Na primeira vez que a API sobe com o banco vazio, o `DataSeeder` lê os `INSERT` do
`Script_Pokedex.sql` e transforma as tabelas relacionais em documentos:

| Tabelas SQL | Coleção MongoDB |
| --- | --- |
| `Pokemon` + `Rel_Pokemon_Type` + `Types` | `pokemons` (tipos embutidos em cada Pokémon) |
| `Types` | `types` |
| `Trainers` + `Rel_Trainer_Pokemon` | `trainers` (lista `pokemonIds`) |

Se a coleção `pokemons` já tiver dados, a carga é ignorada (os cadastros e edições não se perdem).
Para recarregar do zero, apague as coleções no Atlas e reinicie a API.

Exemplo de documento da coleção `pokemons`:

```json
{
  "id": 25,
  "name": "Pikachu",
  "stats": { "hp": 35, "attack": 55, "defense": 30, "specialAttack": 50, "specialDefense": 40, "speed": 90 },
  "types": [ { "id": 5, "name": "Electric" } ]
}
```

## Credenciais (não vão para o GitHub)

A conexão vem da variável de ambiente `MONGODB_URI` (modelo em `.env.example`).
Sem ela, a API tenta um MongoDB local em `mongodb://localhost:27017/pokedex`.

```powershell
# PowerShell (Windows)
$env:MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/pokedex"
```

No IntelliJ: **Run > Edit Configurations > Environment variables** → `MONGODB_URI=...`

No Atlas, libere seu IP em **Network Access**.

## Como executar

```bash
cd backend
mvn spring-boot:run
```

A API fica em `http://localhost:8080`. No log deve aparecer
`Carga do Script_Pokedex.sql concluída: 151 Pokémon, 18 tipos, 12 treinadores.`

## Endpoints

| Método | Endpoint | Descrição | Resposta |
| --- | --- | --- | --- |
| `GET` | `/api/pokemons` | Lista todos os Pokémon (ordenados por ID) | 200 |
| `GET` | `/api/pokemons/{id}` | Busca um Pokémon pelo ID | 200 / 404 |
| `POST` | `/api/pokemons` | Cadastra um Pokémon (sem `id`, usa o próximo livre) | 201 / 400 / 409 |
| `PUT` | `/api/pokemons/{id}` | Atualiza um Pokémon | 200 / 400 / 404 |
| `DELETE` | `/api/pokemons/{id}` | Remove um Pokémon (e tira ele dos treinadores) | 204 / 404 |
| `GET` | `/api/types` | Lista os tipos (filtro e formulário) | 200 |
| `GET` | `/api/trainers` | Lista os treinadores | 200 |

Regras de validação (respondem **400**): nome obrigatório, todos os 6 atributos entre 1 e 255,
no máximo 2 tipos, e cada tipo precisa de um `id` existente (o nome é completado pela API).

Corpo do `POST`/`PUT`:

```json
{
  "name": "Pikachu Shiny",
  "stats": { "hp": 40, "attack": 60, "defense": 35, "specialAttack": 55, "specialDefense": 45, "speed": 95 },
  "types": [ { "id": 5 } ]
}
```

Os endpoints podem ser testados com Postman, Insomnia, Thunder Client ou com o arquivo
[`api.http`](api.http) (IntelliJ / extensão REST Client do VS Code).
