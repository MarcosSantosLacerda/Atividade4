// Cliente da API REST (Spring Boot + MongoDB). Substitui a leitura direta do pokedex-data.json.
const BASE_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'

async function request(path, options = {}) {
  let response
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    })
  } catch {
    throw new Error('Não foi possível conectar à API. Confira se o backend está rodando.')
  }

  if (!response.ok) {
    let message = `Erro ${response.status} ao falar com a API.`
    try {
      const body = await response.json()
      if (body.mensagem) message = body.mensagem
    } catch {
      /* resposta sem JSON */
    }
    throw new Error(message)
  }
  return response.status === 204 ? null : response.json()
}

export const listPokemon = () => request('/pokemons')
export const listTypes = () => request('/types')
export const listTrainers = () => request('/trainers')

export const createPokemon = (pokemon) =>
  request('/pokemons', { method: 'POST', body: JSON.stringify(pokemon) })

export const updatePokemon = (id, pokemon) =>
  request(`/pokemons/${id}`, { method: 'PUT', body: JSON.stringify(pokemon) })

export const deletePokemon = (id) => request(`/pokemons/${id}`, { method: 'DELETE' })
