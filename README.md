# 🎮 Pokédex com Spring Boot + MongoDB

Atividade 04 da disciplina **Desenvolvimento e Integração de Aplicações Web** (PUC Minas).

Continuação da Atividade 03: a Pokédex em **React + Vite** deixou de ler o arquivo
`pokedex-data.json` e passou a buscar os dados de uma **API REST em Spring Boot**,
que guarda tudo no **MongoDB**. Agora também é possível **cadastrar, editar e excluir Pokémon**
pela interface, e as alterações ficam salvas no banco.

## Arquitetura

```text
React + Vite (porta 5173)  →  Spring Boot REST API (porta 8080)  →  MongoDB (Atlas)
```

```text
Script_Pokedex.sql  →  MongoDB  →  Spring Boot REST API  →  React + Vite
```

## Estrutura de pastas

```text
pokedex/
├── frontend/                 # React + Vite (interface da Atividade 03 integrada à API)
│   ├── src/
│   │   ├── components/       # Header, Filters, PokemonList, PokemonDetails, PokemonForm, TrainerList...
│   │   ├── css/              # um CSS por componente
│   │   ├── services/api.js   # chamadas à API (fetch)
│   │   ├── App.jsx           # estados, carga dos dados e composição da tela
│   │   └── utils.js
│   ├── .env.example          # VITE_API_URL (endereço da API)
│   └── package.json
├── backend/                  # Spring Boot + Spring Data MongoDB
│   ├── src/main/java/br/pucminas/pokedex/
│   │   ├── model/            # Pokemon, Stats, PokemonType, Trainer
│   │   ├── repository/       # MongoRepository de cada coleção
│   │   ├── service/          # regras do CRUD e validações
│   │   ├── controller/       # endpoints REST
│   │   └── config/           # carga do Script_Pokedex.sql e CORS
│   ├── src/main/resources/application.properties
│   ├── api.http              # requisições de teste
│   ├── .env.example          # modelo da MONGODB_URI
│   ├── README.md             # detalhes do backend
│   └── pom.xml
├── Script_Pokedex.sql        # dados fornecidos pelo professor
└── README.md
```

## Pré-requisitos

- Java 21 ou mais recente e Maven
- Node.js 18 ou mais recente (com npm)
- Uma conta no [MongoDB Atlas](https://www.mongodb.com/atlas) (ou um MongoDB local)

## 1. Configurar o MongoDB (Atlas)

1. Crie um cluster gratuito no MongoDB Atlas.
2. Em **Database Access**, crie um usuário com senha.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` para qualquer lugar).
4. Em **Connect > Drivers**, copie a connection string e coloque `/pokedex` como nome do banco:

   ```text
   mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/pokedex?appName=Cluster0
   ```

5. Defina essa string na variável de ambiente `MONGODB_URI` **no terminal onde a API vai rodar**:

   ```powershell
   # PowerShell (Windows)
   $env:MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/pokedex?appName=Cluster0"
   ```

   ```bash
   # Linux / macOS
   export MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/pokedex?appName=Cluster0"
   ```

   No IntelliJ: **Run > Edit Configurations > Environment variables** → `MONGODB_URI=...`

> 🔒 **A senha não vai para o GitHub.** O `application.properties` só lê a variável `MONGODB_URI`,
> e o arquivo `.env` está no `.gitignore`. O `backend/.env.example` é só um modelo, sem senha.
> Sem a variável, a API tenta usar um MongoDB local em `mongodb://localhost:27017/pokedex`.

## 2. Rodar o backend

```bash
cd backend
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. Na primeira execução, com o banco vazio, ela popula o MongoDB
a partir do `Script_Pokedex.sql` e mostra no log:
`Carga do Script_Pokedex.sql concluída: 151 Pokémon, 18 tipos, 12 treinadores.`

## 3. Rodar o frontend

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

Abra **http://localhost:5173**. O backend precisa estar rodando; se não estiver, a tela mostra
"Não foi possível conectar à API. O backend está rodando?".

Se a API estiver em outro endereço, copie `frontend/.env.example` para `frontend/.env` e ajuste
`VITE_API_URL` (o padrão é `http://localhost:8080/api`).

## Endpoints da API

| Método | Endpoint | Descrição | Resposta |
| --- | --- | --- | --- |
| `GET` | `/api/pokemons` | Lista todos os Pokémon (ordenados por ID) | 200 |
| `GET` | `/api/pokemons/{id}` | Busca um Pokémon pelo ID | 200 / 404 |
| `POST` | `/api/pokemons` | Cadastra um Pokémon (sem `id`, usa o próximo livre) | 201 / 400 / 409 |
| `PUT` | `/api/pokemons/{id}` | Atualiza um Pokémon | 200 / 400 / 404 |
| `DELETE` | `/api/pokemons/{id}` | Remove um Pokémon (e tira ele dos treinadores) | 204 / 404 |
| `GET` | `/api/types` | Lista os tipos | 200 |
| `GET` | `/api/trainers` | Lista os treinadores | 200 |

Validações (respondem **400** com a mensagem no campo `message`): nome obrigatório, os 6 atributos
entre 1 e 255, no máximo 2 tipos e tipos existentes. Mais detalhes e exemplos de corpo em
[`backend/README.md`](backend/README.md); requisições prontas em [`backend/api.http`](backend/api.http).

## De onde vêm os dados

O `Script_Pokedex.sql` (fornecido pelo professor) é a fonte dos dados. Ao subir com o banco vazio,
o backend lê os `INSERT` do script e transforma as tabelas relacionais em documentos:

| Tabelas SQL | Coleção MongoDB |
| --- | --- |
| `Pokemon` + `Rel_Pokemon_Type` + `Types` | `pokemons` (tipos embutidos em cada Pokémon) |
| `Types` | `types` |
| `Trainers` + `Rel_Trainer_Pokemon` | `trainers` (lista `pokemonIds`) |

Exemplo de documento da coleção `pokemons`:

```json
{
  "id": 25,
  "name": "Pikachu",
  "stats": { "hp": 35, "attack": 55, "defense": 30, "specialAttack": 50, "specialDefense": 40, "speed": 90 },
  "types": [ { "id": 5, "name": "Electric" } ]
}
```

Se a coleção `pokemons` já tiver dados, a carga é ignorada, então cadastros e edições não se perdem.
Para recarregar do zero, apague as coleções no Atlas e reinicie a API.

## Funcionalidades

- Lista dos Pokémon vinda da API, com ID, nome, tipos e atributos
- Pesquisa por nome ou número e filtro por tipo
- Detalhes em modal, com barras de atributos e os treinadores que têm o Pokémon
- **Cadastrar** Pokémon (botão "Novo Pokémon"): nome, 6 atributos, até 2 tipos e ID opcional
- **Editar** Pokémon (botão "Editar" nos detalhes)
- **Excluir** Pokémon (botão "Excluir" nos detalhes, com confirmação)
- Mensagens de erro da API no formulário (ex.: atributo fora de 1–255, ID já existente)
- Área de treinadores (nome, insígnias e time), lida da API
- Extras da Atividade 03: favoritos (no `localStorage`), ordenação, Pokémon aleatório, tema claro/escuro e layout responsivo

As imagens vêm da [PokéAPI sprites](https://github.com/PokeAPI/sprites) pelo ID. Um Pokémon cadastrado
com ID acima de 151 mostra a arte oficial desse número, ou o número quando não houver imagem.

## Tecnologias

- **Frontend:** React 18, Vite 5, `fetch`
- **Backend:** Java, Spring Boot 3.5, Spring Web, Spring Data MongoDB, Maven
- **Banco:** MongoDB Atlas

## Integrantes

- Daniell Cardoso
- Lucas Dias
