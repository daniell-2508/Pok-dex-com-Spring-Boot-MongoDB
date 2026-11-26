// Comunicação com a API Spring Boot (substitui o antigo pokedex-data.json)
const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'

// Faz a requisição e devolve o JSON; se der erro, lança a mensagem da API
async function request(path, options = {}) {
  const response = await fetch(BASE_URL + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })

  if (!response.ok) {
    let message = ''
    try {
      const body = await response.json()
      message = body.message
    } catch {
      // resposta sem JSON: fica com a mensagem genérica
    }
    throw new Error(message || 'Erro ' + response.status + ' ao acessar a API')
  }

  // 204 (DELETE) não tem corpo
  if (response.status === 204) {
    return null
  }
  return response.json()
}

export function getPokemons() {
  return request('/pokemons')
}

export function getPokemon(id) {
  return request('/pokemons/' + id)
}

export function createPokemon(data) {
  return request('/pokemons', { method: 'POST', body: JSON.stringify(data) })
}

export function updatePokemon(id, data) {
  return request('/pokemons/' + id, { method: 'PUT', body: JSON.stringify(data) })
}

export function deletePokemon(id) {
  return request('/pokemons/' + id, { method: 'DELETE' })
}

export function getTypes() {
  return request('/types')
}

export function getTrainers() {
  return request('/trainers')
}
