import { useState, useEffect, useMemo } from 'react'
import Header from './components/Header.jsx'
import SearchBar from './components/SearchBar.jsx'
import Filters from './components/Filters.jsx'
import PokemonList from './components/PokemonList.jsx'
import PokemonDetails from './components/PokemonDetails.jsx'
import TrainerList from './components/TrainerList.jsx'
import PokemonForm from './components/PokemonForm.jsx'
import { getTotal } from './utils.js'
import { getPokemons, getTypes, getTrainers, createPokemon, updatePokemon, deletePokemon } from './services/api.js'
import './css/App.css'

// Lê um valor salvo no navegador (ou devolve o valor padrão)
function loadSaved(key, defaultValue) {
  const saved = localStorage.getItem(key)
  if (saved === null) {
    return defaultValue
  }
  return JSON.parse(saved)
}

function App() {
  // ----- Estados -----
  const [page, setPage] = useState('pokedex') // 'pokedex' ou 'trainers'
  const [search, setSearch] = useState('')
  const [selectedType, setSelectedType] = useState('all')
  const [sortBy, setSortBy] = useState('id')
  const [sortDesc, setSortDesc] = useState(false)
  const [onlyFavorites, setOnlyFavorites] = useState(false)
  const [favorites, setFavorites] = useState(() => loadSaved('pokedex-favorites', []))
  const [theme, setTheme] = useState(() => loadSaved('pokedex-theme', 'dark'))
  const [selectedPokemon, setSelectedPokemon] = useState(null)

  // Dados vindos da API (Spring Boot + MongoDB)
  const [pokemons, setPokemons] = useState([])
  const [types, setTypes] = useState([])
  const [trainers, setTrainers] = useState([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')

  // Formulário de cadastro/edição (editingPokemon = null no cadastro)
  const [formOpen, setFormOpen] = useState(false)
  const [editingPokemon, setEditingPokemon] = useState(null)

  // Busca Pokémon, tipos e treinadores na API
  async function loadData() {
    try {
      const [pokemonData, typeData, trainerData] = await Promise.all([
        getPokemons(),
        getTypes(),
        getTrainers(),
      ])
      setPokemons(pokemonData)
      setTypes(typeData)
      setTrainers(trainerData)
      setLoadError('')
    } catch {
      setLoadError('Não foi possível conectar à API. O backend está rodando?')
    } finally {
      setLoading(false)
    }
  }

  function retryLoad() {
    setLoading(true)
    loadData()
  }

  // ----- Efeitos -----
  // Carrega os dados da API ao abrir a página
  useEffect(() => {
    loadData()
  }, [])

  // Salva os favoritos sempre que mudarem
  useEffect(() => {
    localStorage.setItem('pokedex-favorites', JSON.stringify(favorites))
  }, [favorites])

  // Aplica o tema no <html> e salva a escolha
  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme)
    localStorage.setItem('pokedex-theme', JSON.stringify(theme))
  }, [theme])

  // ----- Estados derivados -----
  // Só os tipos que realmente aparecem em algum Pokémon cadastrado
  const availableTypes = useMemo(() => {
    return types.filter((type) =>
      pokemons.some((p) => p.types.some((t) => t.name === type.name))
    )
  }, [types, pokemons])

  // Lista final: pesquisa + filtro de tipo + favoritos + ordenação
  const visiblePokemon = useMemo(() => {
    const term = search.trim().toLowerCase()

    const filtered = pokemons.filter((p) => {
      const matchesSearch =
        term === '' ||
        p.name.toLowerCase().includes(term) ||
        String(p.id) === term.replace('#', '').replace(/^0+/, '')

      const matchesType =
        selectedType === 'all' || p.types.some((t) => t.name === selectedType)

      const matchesFavorite = !onlyFavorites || favorites.includes(p.id)

      return matchesSearch && matchesType && matchesFavorite
    })

    const sorted = [...filtered].sort((a, b) => {
      let result
      if (sortBy === 'name') {
        result = a.name.localeCompare(b.name)
      } else if (sortBy === 'id') {
        result = a.id - b.id
      } else if (sortBy === 'total') {
        result = getTotal(a.stats) - getTotal(b.stats)
      } else {
        result = a.stats[sortBy] - b.stats[sortBy]
      }
      return sortDesc ? -result : result
    })

    return sorted
  }, [pokemons, search, selectedType, sortBy, sortDesc, onlyFavorites, favorites])

  // ----- Eventos -----
  function toggleFavorite(id) {
    if (favorites.includes(id)) {
      setFavorites(favorites.filter((favId) => favId !== id))
    } else {
      setFavorites([...favorites, id])
    }
  }

  function pickRandom() {
    if (pokemons.length === 0) {
      return
    }
    const index = Math.floor(Math.random() * pokemons.length)
    setSelectedPokemon(pokemons[index])
  }

  function openNewForm() {
    setEditingPokemon(null)
    setFormOpen(true)
  }

  // Fecha os detalhes e abre o formulário já preenchido
  function openEditForm(pokemon) {
    setSelectedPokemon(null)
    setEditingPokemon(pokemon)
    setFormOpen(true)
  }

  function closeForm() {
    setFormOpen(false)
    setEditingPokemon(null)
  }

  // Envia para a API, recarrega a lista do MongoDB e mostra o Pokémon salvo.
  // Se a API recusar (400/409), o erro sobe para o formulário mostrar.
  async function savePokemon(formData) {
    let saved
    if (editingPokemon) {
      saved = await updatePokemon(editingPokemon.id, formData)
    } else {
      saved = await createPokemon(formData)
    }
    await loadData()
    closeForm()
    setSelectedPokemon(saved)
  }

  // Pede confirmação, exclui na API, tira dos favoritos e recarrega Pokémon e treinadores
  async function removePokemon(pokemon) {
    if (!window.confirm('Excluir ' + pokemon.name + '? Essa ação não pode ser desfeita.')) {
      return
    }
    await deletePokemon(pokemon.id)
    setFavorites((current) => current.filter((favId) => favId !== pokemon.id))
    setSelectedPokemon(null)
    await loadData()
  }

  function clearFilters() {
    setSearch('')
    setSelectedType('all')
    setOnlyFavorites(false)
  }

  function toggleTheme() {
    setTheme(theme === 'dark' ? 'light' : 'dark')
  }

  return (
    <div className="app">
      <Header
        page={page}
        onChangePage={setPage}
        theme={theme}
        onToggleTheme={toggleTheme}
      />

      <main className="app-main">
        {loading && <p className="status-message">Carregando...</p>}

        {!loading && loadError && (
          <div className="status-message error">
            <p>{loadError}</p>
            <button className="action-btn" onClick={retryLoad}>
              Tentar de novo
            </button>
          </div>
        )}

        {!loading && !loadError && page === 'pokedex' && (
          <>
            <section className="toolbar">
              <SearchBar value={search} onChange={setSearch} />
              <Filters
                types={availableTypes}
                selectedType={selectedType}
                onSelectType={setSelectedType}
                sortBy={sortBy}
                onChangeSort={setSortBy}
                sortDesc={sortDesc}
                onToggleSortDirection={() => setSortDesc(!sortDesc)}
                onlyFavorites={onlyFavorites}
                onToggleOnlyFavorites={() => setOnlyFavorites(!onlyFavorites)}
                favoritesCount={favorites.length}
                onRandom={pickRandom}
                onNew={openNewForm}
              />
            </section>

            <p className="result-count">
              {visiblePokemon.length} de {pokemons.length} Pokémon
            </p>

            <PokemonList
              pokemon={visiblePokemon}
              favorites={favorites}
              onSelect={setSelectedPokemon}
              onToggleFavorite={toggleFavorite}
              onClearFilters={clearFilters}
            />
          </>
        )}

        {!loading && !loadError && page === 'trainers' && (
          <TrainerList
            trainers={trainers}
            allPokemon={pokemons}
            onSelectPokemon={setSelectedPokemon}
          />
        )}
      </main>

      <footer className="app-footer">
        Atividade 04 · Pokédex com React + Spring Boot + MongoDB · Imagens: PokéAPI
      </footer>

      {selectedPokemon && (
        <PokemonDetails
          pokemon={selectedPokemon}
          isFavorite={favorites.includes(selectedPokemon.id)}
          onToggleFavorite={toggleFavorite}
          onClose={() => setSelectedPokemon(null)}
          trainers={trainers}
          onEdit={openEditForm}
          onDelete={removePokemon}
        />
      )}

      {formOpen && (
        <PokemonForm
          pokemon={editingPokemon}
          types={types}
          onSave={savePokemon}
          onClose={closeForm}
        />
      )}
    </div>
  )
}

export default App
