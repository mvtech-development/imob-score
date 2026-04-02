import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import { hasExactDigits, maskCep, maskCnpj, maskCpf, maskPhoneBR, onlyDigits } from '../utils/formatters'

const SIGNUP_INITIAL = {
  name: '',
  phone: '',
  city: '',
  agencyName: '',
  agencyId: '',
  accountType: 'AGENCY',
  cpf: '',
  cnpj: '',
  cep: '',
  street: '',
  neighborhood: '',
  addressNumber: '',
  addressComplement: '',
  email: '',
  password: ''
}

const LOGIN_INITIAL = {
  email: '',
  password: ''
}

export default function AuthPage() {
  const navigate = useNavigate()
  const [mode, setMode] = useState('signup')
  const [signup, setSignup] = useState(SIGNUP_INITIAL)
  const [login, setLogin] = useState(LOGIN_INITIAL)
  const [agencies, setAgencies] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [cepLoading, setCepLoading] = useState(false)
  const [cepStatus, setCepStatus] = useState('')
  const [cepLocked, setCepLocked] = useState(false)

  useEffect(() => {
    api.get('/public/auth/agencies')
      .then((response) => setAgencies(response.data || []))
      .catch(() => setAgencies([]))
  }, [])

  useEffect(() => {
    if (signup.accountType !== 'AGENCY') {
      setCepLoading(false)
      setCepStatus('')
      setCepLocked(false)
      return
    }

    const cepDigits = onlyDigits(signup.cep)
    if (cepDigits.length !== 8 || cepLocked) {
      setCepLoading(false)
      return
    }

    let cancelled = false
    const timer = setTimeout(async () => {
      setCepLoading(true)
      setCepStatus('')
      try {
        const response = await fetch(`https://viacep.com.br/ws/${cepDigits}/json/`)
        const data = await response.json()
        if (!response.ok || data.erro) {
          throw new Error('CEP nao encontrado. Confira e tente novamente.')
        }
        if (cancelled) return

        setSignup((prev) => {
          if (onlyDigits(prev.cep) !== cepDigits) {
            return prev
          }
          return {
            ...prev,
            cep: maskCep(cepDigits),
            street: data.logradouro || '',
            neighborhood: data.bairro || '',
            city: data.localidade || ''
          }
        })
        setCepLocked(true)
        setCepStatus('Endereco preenchido automaticamente.')
      } catch (err) {
        if (cancelled) return
        setCepStatus(err.message || 'Nao foi possivel consultar o CEP agora.')
      } finally {
        if (!cancelled) {
          setCepLoading(false)
        }
      }
    }, 350)

    return () => {
      cancelled = true
      clearTimeout(timer)
    }
  }, [signup.accountType, signup.cep, cepLocked])

  const title = useMemo(() => {
    if (mode === 'login') return 'Entrar na plataforma'
    return signup.accountType === 'AGENCY' ? 'Cadastro de Imobiliaria' : 'Cadastro de Corretor'
  }, [mode, signup.accountType])

  const handleAuthSuccess = (data) => {
    localStorage.setItem('imob_auth_token', data.token)
    localStorage.setItem('imob_auth_user', JSON.stringify(data))

    if (data.accountType === 'BROKER') {
      navigate(`/dashboard/broker/${data.brokerId}`)
      return
    }

    navigate(`/dashboard/agency/${data.agencyId}`)
  }

  const onSubmit = async (event) => {
    event.preventDefault()
    setLoading(true)
    setError('')

    try {
      if (mode === 'signup') {
        if (!hasExactDigits(signup.phone, 11)) {
          throw new Error('Telefone invalido. Use 11 digitos no formato (XX) X XXXX-XXXX.')
        }

        const normalizedName = signup.name.trim()
        const normalizedCity = signup.city.trim()
        const normalizedEmail = signup.email.trim()
        const phoneDigits = onlyDigits(signup.phone)
        const cpfDigits = onlyDigits(signup.cpf)
        const cnpjDigits = onlyDigits(signup.cnpj)
        const cepDigits = onlyDigits(signup.cep)

        if (signup.accountType === 'AGENCY') {
          if (!hasExactDigits(cnpjDigits, 14)) {
            throw new Error('CNPJ invalido. Use 14 digitos.')
          }
          if (!hasExactDigits(cepDigits, 8)) {
            throw new Error('CEP invalido. Use 8 digitos.')
          }
          if (!signup.street.trim() || !signup.neighborhood.trim() || !normalizedCity) {
            throw new Error('Preencha o CEP para carregar logradouro, bairro e cidade.')
          }
          if (!signup.addressNumber.trim()) {
            throw new Error('Numero do endereco e obrigatorio.')
          }
        }
        if (signup.accountType === 'BROKER' && !hasExactDigits(cpfDigits, 11)) {
          throw new Error('CPF invalido. Use 11 digitos no formato 123-456-789-00.')
        }

        const payload = {
          ...signup,
          name: normalizedName,
          phone: phoneDigits,
          city: normalizedCity,
          agencyName: signup.accountType === 'AGENCY' ? signup.agencyName.trim() : null,
          agencyId: signup.accountType === 'BROKER' ? Number(signup.agencyId) : null,
          cpf: signup.accountType === 'BROKER' ? cpfDigits : null,
          cnpj: signup.accountType === 'AGENCY' ? cnpjDigits : null,
          cep: signup.accountType === 'AGENCY' ? cepDigits : null,
          street: signup.accountType === 'AGENCY' ? signup.street.trim() : null,
          neighborhood: signup.accountType === 'AGENCY' ? signup.neighborhood.trim() : null,
          addressNumber: signup.accountType === 'AGENCY' ? signup.addressNumber.trim() : null,
          addressComplement: signup.accountType === 'AGENCY' ? signup.addressComplement.trim() || null : null,
          email: normalizedEmail
        }

        if (signup.accountType === 'BROKER' && !signup.agencyId) {
          throw new Error('Selecione uma imobiliaria para cadastrar o corretor.')
        }

        const { data } = await api.post('/public/auth/signup', payload)
        handleAuthSuccess(data)
      } else {
        const { data } = await api.post('/public/auth/login', login)
        handleAuthSuccess(data)
      }
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Nao foi possivel autenticar agora.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="auth-layout">
      <section className="auth-hero">
        <p className="eyebrow">Imob Score Platform</p>
        <h1>Onboarding moderno para imobiliaria e corretor em um unico fluxo</h1>
        <p>
          Cadastre sua operacao em poucos campos, conecte corretores a imobiliarias existentes
          e acompanhe leads qualificados com visao clara por corretor.
        </p>
      </section>

      <section className="auth-card">
        <div className="auth-switch">
          <button type="button" className={mode === 'signup' ? 'active' : ''} onClick={() => setMode('signup')}>Signup</button>
          <button type="button" className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Sign-in</button>
        </div>

        <h2>{title}</h2>

        <form onSubmit={onSubmit} className="auth-form">
          {mode === 'signup' && (
            <>
              <div className="role-picker">
                <button
                  type="button"
                  className={signup.accountType === 'AGENCY' ? 'active' : ''}
                  onClick={() => setSignup((prev) => ({ ...prev, accountType: 'AGENCY' }))}
                >
                  Sou imobiliaria
                </button>
                <button
                  type="button"
                  className={signup.accountType === 'BROKER' ? 'active' : ''}
                  onClick={() => setSignup((prev) => ({ ...prev, accountType: 'BROKER' }))}
                >
                  Sou Corretor
                </button>
              </div>

              <label>Nome</label>
              <input value={signup.name} onChange={(e) => setSignup((prev) => ({ ...prev, name: e.target.value }))} required />

              <label>Telefone</label>
              <input
                placeholder="(11) 9 8765-4321"
                value={signup.phone}
                maxLength={16}
                onChange={(e) => setSignup((prev) => ({ ...prev, phone: maskPhoneBR(e.target.value) }))}
                required
              />

              {signup.accountType === 'AGENCY' ? (
                <>
                  <label>Nome da imobiliaria</label>
                  <input
                    value={signup.agencyName}
                    onChange={(e) => setSignup((prev) => ({ ...prev, agencyName: e.target.value }))}
                    required
                  />

                  <label>CNPJ</label>
                  <input
                    placeholder="12-345-678/0001-90"
                    value={signup.cnpj}
                    maxLength={18}
                    onChange={(e) => setSignup((prev) => ({ ...prev, cnpj: maskCnpj(e.target.value) }))}
                    required
                  />

                  <label>CEP</label>
                  <input
                    placeholder="00000-000"
                    value={signup.cep}
                    maxLength={9}
                    readOnly={cepLocked}
                    onChange={(e) => {
                      const maskedCep = maskCep(e.target.value)
                      setSignup((prev) => ({
                        ...prev,
                        cep: maskedCep,
                        street: '',
                        neighborhood: '',
                        city: ''
                      }))
                      setCepStatus('')
                    }}
                    required
                  />
                  {cepLoading && <small className="hint">Consultando CEP...</small>}
                  {!cepLoading && cepStatus && <small className={cepLocked ? 'hint success' : 'error'}>{cepStatus}</small>}
                  {cepLocked && (
                    <button
                      type="button"
                      className="ghost"
                      onClick={() => {
                        setCepLocked(false)
                        setCepStatus('')
                        setSignup((prev) => ({
                          ...prev,
                          cep: '',
                          street: '',
                          neighborhood: '',
                          city: ''
                        }))
                      }}
                    >
                      Alterar CEP
                    </button>
                  )}

                  <label>Logradouro</label>
                  <input value={signup.street} readOnly required />

                  <label>Bairro</label>
                  <input value={signup.neighborhood} readOnly required />

                  <label>Cidade</label>
                  <input value={signup.city} readOnly required />

                  <label>Numero</label>
                  <input
                    value={signup.addressNumber}
                    onChange={(e) => setSignup((prev) => ({ ...prev, addressNumber: e.target.value }))}
                    required
                  />

                  <label>Complemento</label>
                  <input
                    value={signup.addressComplement}
                    onChange={(e) => setSignup((prev) => ({ ...prev, addressComplement: e.target.value }))}
                  />
                </>
              ) : (
                <>
                  <label>Imobiliaria vinculada</label>
                  <select
                    value={signup.agencyId}
                    onChange={(e) => setSignup((prev) => ({ ...prev, agencyId: e.target.value }))}
                    required
                  >
                    <option value="">Selecione uma imobiliaria</option>
                    {agencies.map((agency) => (
                      <option key={agency.id} value={agency.id}>
                        {agency.name}{agency.city ? ` - ${agency.city}` : ''}
                      </option>
                    ))}
                  </select>
                  {agencies.length === 0 && <small className="hint">Nenhuma imobiliaria cadastrada ainda.</small>}

                  <label>CPF</label>
                  <input
                    placeholder="123-456-789-00"
                    value={signup.cpf}
                    maxLength={14}
                    onChange={(e) => setSignup((prev) => ({ ...prev, cpf: maskCpf(e.target.value) }))}
                    required
                  />

                  <label>Cidade</label>
                  <input value={signup.city} onChange={(e) => setSignup((prev) => ({ ...prev, city: e.target.value }))} required />
                </>
              )}
            </>
          )}

          <label>Email</label>
          <input
            type="email"
            value={mode === 'signup' ? signup.email : login.email}
            onChange={(e) => mode === 'signup'
              ? setSignup((prev) => ({ ...prev, email: e.target.value }))
              : setLogin((prev) => ({ ...prev, email: e.target.value }))}
            required
          />

          <label>Senha</label>
          <input
            type="password"
            minLength={6}
            value={mode === 'signup' ? signup.password : login.password}
            onChange={(e) => mode === 'signup'
              ? setSignup((prev) => ({ ...prev, password: e.target.value }))
              : setLogin((prev) => ({ ...prev, password: e.target.value }))}
            required
          />

          {error && <p className="error">{error}</p>}

          <button className="primary" type="submit" disabled={loading}>
            {loading ? 'Processando...' : mode === 'signup' ? 'Criar conta' : 'Entrar'}
          </button>
        </form>
      </section>
    </main>
  )
}
