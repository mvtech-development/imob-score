import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import ChatFlow from '../components/ChatFlow'
import api from '../services/api'
import { onlyDigits, parseCurrencyBRL } from '../utils/formatters'

export default function QualificationPage() {
  const { linkSlug } = useParams()
  const [step, setStep] = useState(0)
  const [linkData, setLinkData] = useState(null)
  const [leadId, setLeadId] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [values, setValues] = useState({})

  useEffect(() => {
    api.get(`/public/q/${linkSlug}`).then(r => setLinkData(r.data))
  }, [linkSlug])

  const onNext = async () => {
    const effectiveCapitalSource = resolveEffectiveCapitalSource(values)

    if (step === 4 && !leadId) {
      setLoading(true)
      setError('')
      try {
        const {
          propertyTypeOther,
          preApprovedGapStrategy,
          ocrFinancingValidated,
          ocrFinancingConsortium,
          ocrFinancingCreditAmount,
          ...baseValues
        } = values
        const normalizedPropertyType = values.propertyType === 'OUTRO'
          ? (values.propertyTypeOther || '').trim()
          : values.propertyType

        const payload = {
          ...baseValues,
          capitalSource: effectiveCapitalSource,
          phone: onlyDigits(values.phone),
          propertyType: normalizedPropertyType || null,
          desiredPropertyValue: parseCurrencyBRL(values.desiredPropertyValue),
          availableOwnFunds: parseCurrencyBRL(values.availableOwnFunds),
          grossFamilyIncome: parseCurrencyBRL(values.grossFamilyIncome),
          downPayment: parseCurrencyBRL(values.downPayment),
          preApprovedCreditValue: parseCurrencyBRL(values.preApprovedCreditValue),
          agencyId: linkData.agencyId,
          brokerId: linkData.brokerId
        }
        const response = await api.post('/public/leads', payload)
        setLeadId(response.data.leadId)
      } catch (err) {
        setError(err.response?.data?.message || 'Nao foi possivel enviar os dados agora.')
        return
      } finally {
        setLoading(false)
      }
    }

    if (step === 4 && effectiveCapitalSource === 'OWN_FUNDS') {
      setStep(6)
      return
    }

    setStep(prev => Math.min(prev + 1, 6))
  }

  const onPrev = () => {
    setError('')
    setStep(prev => Math.max(prev - 1, 0))
  }

  const onUpload = async (type, file) => {
    if (!leadId || !file) return
    setError('')
    const effectiveCapitalSource = resolveEffectiveCapitalSource(values)
    const preApprovedFlow = effectiveCapitalSource === 'PRE_APPROVED_CREDIT'
      || effectiveCapitalSource === 'PRE_APPROVED_CREDIT_PLUS_FINANCING'

    if (type === 'FINANCING_PROOF' && preApprovedFlow) onChange('ocrFinancingValidated', false)

    const data = new FormData()
    data.append('type', type)
    data.append('file', file)
    try {
      const response = await api.post(`/public/leads/${leadId}/upload`, data)
      const upload = response.data
      if (type === 'FINANCING_PROOF' && preApprovedFlow) {
        onChange('ocrFinancingValidated', Boolean(upload.ocrValidated))
        onChange('ocrFinancingConsortium', upload.extractedConsortium || '')
        onChange('ocrFinancingCreditAmount', upload.extractedCreditAmount || '')
      }
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Nao foi possivel processar anexo agora.')
    }
  }

  const onChange = (field, value) => setValues(prev => ({ ...prev, [field]: value }))

  if (!linkData) return <div className="page">Carregando...</div>

  return (
    <main className="page">
      <header>
        <h1>{linkData.agencyName}</h1>
        <p>Atendimento com {linkData.brokerName}</p>
      </header>
      {error && <p className="error">{error}</p>}
      <ChatFlow
        step={step}
        values={values}
        onChange={onChange}
        onNext={onNext}
        onPrev={onPrev}
        loading={loading}
        onUpload={onUpload}
      />
    </main>
  )
}

function resolveEffectiveCapitalSource(values) {
  if (values.capitalSource !== 'PRE_APPROVED_CREDIT') {
    return values.capitalSource
  }

  const desiredValue = parseCurrencyBRL(values.desiredPropertyValue) || 0
  const letterValue = parseCurrencyBRL(values.preApprovedCreditValue) || 0
  const hasShortfall = desiredValue > 0 && letterValue > 0 && letterValue < desiredValue
  if (hasShortfall && values.preApprovedGapStrategy === 'FINANCING') {
    return 'PRE_APPROVED_CREDIT_PLUS_FINANCING'
  }

  return 'PRE_APPROVED_CREDIT'
}
