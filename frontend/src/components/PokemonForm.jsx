import { useState, useEffect } from 'react'
import TypeBadge from './TypeBadge.jsx'
import { STATS } from '../utils.js'
import '../css/PokemonDetails.css'
import '../css/PokemonForm.css'

const MAX_TYPES = 2

// Valores iniciais do formulário (vazio no cadastro, preenchido na edição)
function initialStats(pokemon) {
  const stats = {}
  STATS.forEach((stat) => {
    stats[stat.key] = pokemon ? String(pokemon.stats[stat.key]) : ''
  })
  return stats
}

// Formulário em modal para cadastrar (pokemon = null) ou editar um Pokémon
function PokemonForm({ pokemon, types, onSave, onClose }) {
  const isEditing = pokemon !== null

  const [id, setId] = useState('')
  const [name, setName] = useState(isEditing ? pokemon.name : '')
  const [stats, setStats] = useState(() => initialStats(pokemon))
  const [typeIds, setTypeIds] = useState(isEditing ? pokemon.types.map((t) => t.id) : [])
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  // "Typeless" não entra na escolha: nenhum tipo marcado já é "sem tipo"
  const selectableTypes = types.filter((type) => type.name !== 'Typeless')

  // Fecha com ESC e trava a rolagem da página por trás
  useEffect(() => {
    function handleKey(event) {
      if (event.key === 'Escape') {
        onClose()
      }
    }
    document.addEventListener('keydown', handleKey)
    document.body.style.overflow = 'hidden'

    return () => {
      document.removeEventListener('keydown', handleKey)
      document.body.style.overflow = ''
    }
  }, [onClose])

  function changeStat(key, value) {
    setStats({ ...stats, [key]: value })
  }

  function toggleType(typeId) {
    if (typeIds.includes(typeId)) {
      setTypeIds(typeIds.filter((t) => t !== typeId))
    } else if (typeIds.length < MAX_TYPES) {
      setTypeIds([...typeIds, typeId])
    }
  }

  async function handleSubmit(event) {
    event.preventDefault()

    // Monta o corpo no formato da API (nos tipos basta o id)
    const data = {
      name: name,
      stats: {},
      types: typeIds.map((typeId) => ({ id: typeId })),
    }
    STATS.forEach((stat) => {
      data.stats[stat.key] = Number(stats[stat.key])
    })
    if (!isEditing && id.trim() !== '') {
      data.id = Number(id)
    }

    setSaving(true)
    setError('')
    try {
      await onSave(data)
    } catch (err) {
      // Mostra a mensagem que veio da API (400 / 409)
      setError(err.message || 'Não foi possível salvar o Pokémon.')
      setSaving(false)
    }
  }

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div
        className="modal form-modal"
        onClick={(event) => event.stopPropagation()}
        role="dialog"
        aria-modal="true"
        aria-label={isEditing ? 'Editar ' + pokemon.name : 'Novo Pokémon'}
      >
        <button className="modal-close" onClick={onClose} aria-label="Fechar">
          ✕
        </button>

        {/* noValidate: quem valida é a API, e a mensagem dela aparece abaixo */}
        <form className="pokemon-form" onSubmit={handleSubmit} noValidate>
          <h2 className="form-title">{isEditing ? 'Editar ' + pokemon.name : 'Novo Pokémon'}</h2>

          {!isEditing && (
            <label className="form-field">
              ID (opcional)
              <input
                type="number"
                min="1"
                value={id}
                onChange={(event) => setId(event.target.value)}
                placeholder="Vazio = próximo número livre"
              />
            </label>
          )}

          <label className="form-field">
            Nome
            <input
              type="text"
              value={name}
              onChange={(event) => setName(event.target.value)}
              placeholder="Ex.: Pikachu"
              autoFocus
            />
          </label>

          <h3 className="modal-section-title">Atributos (1 a 255)</h3>
          <div className="form-stats">
            {STATS.map((stat) => (
              <label key={stat.key} className="form-field">
                {stat.label}
                <input
                  type="number"
                  min="1"
                  max="255"
                  value={stats[stat.key]}
                  onChange={(event) => changeStat(stat.key, event.target.value)}
                />
              </label>
            ))}
          </div>

          <h3 className="modal-section-title">
            Tipos ({typeIds.length}/{MAX_TYPES})
          </h3>
          <div className="form-types" role="group" aria-label="Tipos">
            {selectableTypes.map((type) => {
              const selected = typeIds.includes(type.id)
              const blocked = !selected && typeIds.length >= MAX_TYPES
              return (
                <button
                  key={type.id}
                  type="button"
                  className={selected ? 'type-chip active' : 'type-chip'}
                  onClick={() => toggleType(type.id)}
                  disabled={blocked}
                  aria-pressed={selected}
                >
                  <TypeBadge name={type.name} />
                </button>
              )
            })}
          </div>

          {error && (
            <p className="form-error" role="alert">
              {error}
            </p>
          )}

          <div className="form-actions">
            <button type="button" className="action-btn" onClick={onClose}>
              Cancelar
            </button>
            <button type="submit" className="action-btn active" disabled={saving}>
              {saving ? 'Salvando...' : isEditing ? 'Salvar alterações' : 'Cadastrar'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default PokemonForm
