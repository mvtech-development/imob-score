import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import api from '../services/api'
import LeadTable from '../components/LeadTable'
import BrokerLeadCards from '../components/BrokerLeadCards'
import { hasExactDigits, maskCpf, maskPhoneBR, onlyDigits } from '../utils/formatters'

const NEW_BROKER_INITIAL = {
  name: '',
  phone: '',
  cpf: '',
  city: '',
  email: '',
  password: ''
}

export default function DashboardPage({ mode }) {
  const navigate = useNavigate()
  const params = useParams()
  const id = mode === 'broker' ? params.brokerId : params.agencyId
  const [data, setData] = useState(null)
  const [agencySettings, setAgencySettings] = useState({
    financingAnnualInterestRatePercent: '12',
    serasaLowScoreThreshold: '400'
  })
  const [savingSettings, setSavingSettings] = useState(false)
  const [settingsError, setSettingsError] = useState('')
  const [settingsSuccess, setSettingsSuccess] = useState('')
  const [newBroker, setNewBroker] = useState(NEW_BROKER_INITIAL)
  const [savingBroker, setSavingBroker] = useState(false)
  const [brokerError, setBrokerError] = useState('')

  useEffect(() => {
    const token = localStorage.getItem('imob_auth_token')
    if (!token) {
      navigate('/')
      return
    }

    const load = async () => {
      try {
        if (mode === 'agency') {
          const [dashboardResponse, settingsResponse] = await Promise.all([
            api.get(`/dashboard/${mode}/${id}`),
            api.get(`/agencies/${id}/settings`)
          ])
          setData(dashboardResponse.data)
          setAgencySettings({
            financingAnnualInterestRatePercent: String(settingsResponse.data.financingAnnualInterestRatePercent ?? '12'),
            serasaLowScoreThreshold: String(settingsResponse.data.serasaLowScoreThreshold ?? '400')
          })
          return
        }

        const dashboardResponse = await api.get(`/dashboard/${mode}/${id}`)
        setData(dashboardResponse.data)
      } catch {
        navigate('/')
      }
    }

    load()
  }, [mode, id, navigate])

  const authUser = JSON.parse(localStorage.getItem('imob_auth_user') || 'null')
  const canManageBrokers = authUser?.accountType === 'AGENCY'

  const onLogout = () => {
    localStorage.removeItem('imob_auth_token')
    localStorage.removeItem('imob_auth_user')
    navigate('/')
  }

  const onCreateBroker = async (event) => {
    event.preventDefault()
    setSavingBroker(true)
    setBrokerError('')
    try {
      if (!hasExactDigits(newBroker.phone, 11)) {
        throw new Error('Telefone invalido. Use 11 digitos no formato (XX) X XXXX-XXXX.')
      }
      if (!hasExactDigits(newBroker.cpf, 11)) {
        throw new Error('CPF invalido. Use 11 digitos no formato 123-456-789-00.')
      }

      await api.post('/brokers', {
        ...newBroker,
        phone: onlyDigits(newBroker.phone),
        cpf: onlyDigits(newBroker.cpf)
      })
      setNewBroker(NEW_BROKER_INITIAL)
      const refreshed = await api.get(`/dashboard/${mode}/${id}`)
      setData(refreshed.data)
    } catch (err) {
      setBrokerError(err.response?.data?.message || err.message || 'Nao foi possivel criar corretor agora.')
    } finally {
      setSavingBroker(false)
    }
  }

  const onSaveAgencySettings = async (event) => {
    event.preventDefault()
    setSavingSettings(true)
    setSettingsError('')
    setSettingsSuccess('')
    try {
      const annualRate = Number(agencySettings.financingAnnualInterestRatePercent)
      const serasaThreshold = Number(agencySettings.serasaLowScoreThreshold)

      if (!Number.isFinite(annualRate) || annualRate <= 0 || annualRate > 100) {
        throw new Error('Taxa de juros anual invalida. Use um valor entre 0 e 100.')
      }

      if (!Number.isFinite(serasaThreshold) || serasaThreshold < 0 || serasaThreshold > 1000) {
        throw new Error('Corte Serasa invalido. Use um valor entre 0 e 1000.')
      }

      const response = await api.put(`/agencies/${id}/settings`, {
        financingAnnualInterestRatePercent: annualRate,
        serasaLowScoreThreshold: Math.round(serasaThreshold)
      })

      setAgencySettings({
        financingAnnualInterestRatePercent: String(response.data.financingAnnualInterestRatePercent),
        serasaLowScoreThreshold: String(response.data.serasaLowScoreThreshold)
      })
      setSettingsSuccess('Configuracoes salvas para esta imobiliaria.')
    } catch (err) {
      setSettingsError(err.response?.data?.message || err.message || 'Nao foi possivel salvar configuracoes.')
    } finally {
      setSavingSettings(false)
    }
  }

  if (!data) return <div className="page">Carregando dashboard...</div>

  return (
    <main className="page dashboard">
      <header className="dashboard-head">
        <h1>Dashboard {mode === 'broker' ? 'Corretor' : 'Imobiliaria'}</h1>
        <button type="button" className="ghost" onClick={onLogout}>Sair</button>
      </header>
      <div className="stats">
        <div><strong>{data.totalLeads}</strong><span>Total de leads</span></div>
        <div><strong>{data.highQualityLeads}</strong><span>Leads HIGH</span></div>
        {'completionRate' in data && <div><strong>{data.completionRate.toFixed(1)}%</strong><span>Taxa de conclusão</span></div>}
      </div>

      {mode === 'agency' && canManageBrokers && (
        <section className="agency-settings">
          <h2>Configuracoes de score por imobiliaria</h2>
          <form className="agency-settings-form" onSubmit={onSaveAgencySettings}>
            <label>
              Taxa de juros anual para simulacao de financiamento (%)
              <input
                type="number"
                step="0.01"
                min="0.01"
                max="100"
                value={agencySettings.financingAnnualInterestRatePercent}
                onChange={(e) => setAgencySettings({
                  ...agencySettings,
                  financingAnnualInterestRatePercent: e.target.value
                })}
                required
              />
            </label>
            <label>
              Score Serasa limite para LOW
              <input
                type="number"
                min="0"
                max="1000"
                value={agencySettings.serasaLowScoreThreshold}
                onChange={(e) => setAgencySettings({
                  ...agencySettings,
                  serasaLowScoreThreshold: e.target.value
                })}
                required
              />
            </label>
            <button type="submit" disabled={savingSettings}>
              {savingSettings ? 'Salvando configuracoes...' : 'Salvar configuracoes'}
            </button>
          </form>
          {settingsError && <p className="error">{settingsError}</p>}
          {settingsSuccess && <p className="hint success">{settingsSuccess}</p>}
        </section>
      )}

      {mode === 'agency' && canManageBrokers && (
        <section className="broker-onboarding">
          <h2>Cadastrar novo corretor</h2>
          <form className="broker-form" onSubmit={onCreateBroker}>
            <input placeholder="Nome" value={newBroker.name} onChange={(e) => setNewBroker({ ...newBroker, name: e.target.value })} required />
            <input
              placeholder="Telefone"
              value={newBroker.phone}
              maxLength={16}
              onChange={(e) => setNewBroker({ ...newBroker, phone: maskPhoneBR(e.target.value) })}
              required
            />
            <input
              placeholder="CPF"
              value={newBroker.cpf}
              maxLength={14}
              onChange={(e) => setNewBroker({ ...newBroker, cpf: maskCpf(e.target.value) })}
              required
            />
            <input placeholder="Cidade" value={newBroker.city} onChange={(e) => setNewBroker({ ...newBroker, city: e.target.value })} required />
            <input placeholder="Email" type="email" value={newBroker.email} onChange={(e) => setNewBroker({ ...newBroker, email: e.target.value })} required />
            <input placeholder="Senha" type="password" minLength={6} value={newBroker.password} onChange={(e) => setNewBroker({ ...newBroker, password: e.target.value })} required />
            <button type="submit" disabled={savingBroker}>{savingBroker ? 'Salvando...' : 'Adicionar corretor'}</button>
          </form>
          {brokerError && <p className="error">{brokerError}</p>}
        </section>
      )}

      {mode === 'agency' && Array.isArray(data.brokers) ? (
        <section className="broker-breakdown">
          <h2>Leads qualificados por corretor da imobiliaria</h2>
          {data.brokers.map((broker) => (
            <article key={broker.brokerId} className="broker-card">
              <h3>{broker.brokerName}</h3>
              <p>
                Link de qualificação:{' '}
                {broker.qualificationLinkSlug
                  ? <a href={`/q/${broker.qualificationLinkSlug}`} target="_blank" rel="noreferrer">/q/{broker.qualificationLinkSlug}</a>
                  : 'Nao configurado'}
              </p>
              <div className="stats">
                <div><strong>{broker.totalLeads}</strong><span>Leads do corretor</span></div>
                <div><strong>{broker.highQualityLeads}</strong><span>HIGH do corretor</span></div>
              </div>
              <LeadTable leads={broker.leads || []} />
            </article>
          ))}
        </section>
      ) : (
        mode === 'broker'
          ? <BrokerLeadCards leads={data.leads || []} />
          : <LeadTable leads={data.leads || []} />
      )}
    </main>
  )
}
