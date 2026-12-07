import { useState } from 'react'
import { STATS, MAX_STAT } from '../utils/pokemon'
import { createPokemon, updatePokemon } from '../services/api'
import Modal from './Modal'

const MAX_TYPES = 2

// Formulário de cadastro e edição. Se `pokemon` vier preenchido, edita; senão, cadastra.
export default function PokemonForm({ pokemon, types, onClose, onSaved }) {
  const editing = Boolean(pokemon)
  // "Typeless" (id 0) é o estado sem tipo: não aparece como opção.
  const choices = types.filter((t) => t.id !== 0)

  const [name, setName] = useState(pokemon?.name ?? '')
  const [stats, setStats] = useState(
    pokemon?.stats ?? Object.fromEntries(STATS.map(({ key }) => [key, 50])),
  )
  const [typeIds, setTypeIds] = useState(
    (pokemon?.types ?? []).filter((t) => t.id !== 0).map((t) => t.id),
  )
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  const toggleType = (id) =>
    setTypeIds((prev) => (prev.includes(id) ? prev.filter((t) => t !== id) : [...prev, id]))

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setSaving(true)
    const body = {
      name: name.trim(),
      stats,
      types: typeIds.map((id) => ({ id })), // o servidor preenche o nome do tipo
    }
    try {
      const saved = editing ? await updatePokemon(pokemon.id, body) : await createPokemon(body)
      onSaved(saved)
    } catch (err) {
      setError(err.message)
      setSaving(false)
    }
  }

  return (
    <Modal title={editing ? `Editar ${pokemon.name}` : 'Novo Pokémon'} onClose={onClose}>
      <form className="pokemon-form" onSubmit={handleSubmit}>
        <h2>{editing ? `Editar ${pokemon.name}` : 'Novo Pokémon'}</h2>

        <label className="pokemon-form__field">
          <span>Nome</span>
          <input
            value={name}
            onChange={(e) => setName(e.target.value)}
            maxLength={40}
            required
            autoFocus
          />
        </label>

        <fieldset className="pokemon-form__types">
          <legend>Tipos (até {MAX_TYPES})</legend>
          {choices.map((t) => {
            const checked = typeIds.includes(t.id)
            return (
              <label key={t.id} className={`pokemon-form__type ${checked ? 'is-on' : ''}`}>
                <input
                  type="checkbox"
                  checked={checked}
                  disabled={!checked && typeIds.length >= MAX_TYPES}
                  onChange={() => toggleType(t.id)}
                />
                {t.name}
              </label>
            )
          })}
        </fieldset>

        <div className="pokemon-form__stats">
          {STATS.map(({ key, label }) => (
            <label key={key} className="pokemon-form__field">
              <span>{label}</span>
              <input
                type="number"
                min="1"
                max={MAX_STAT}
                value={stats[key]}
                onChange={(e) => setStats((s) => ({ ...s, [key]: Number(e.target.value) }))}
                required
              />
            </label>
          ))}
        </div>

        {error && (
          <p className="notice notice--error" role="alert">
            {error}
          </p>
        )}

        <div className="pokemon-form__actions">
          <button type="button" className="btn" onClick={onClose} disabled={saving}>
            Cancelar
          </button>
          <button type="submit" className="btn btn--primary" disabled={saving}>
            {saving ? 'Salvando...' : editing ? 'Salvar alterações' : 'Cadastrar'}
          </button>
        </div>
      </form>
    </Modal>
  )
}
