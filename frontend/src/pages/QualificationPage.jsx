import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import ChatFlow from '../components/ChatFlow'
import api from '../services/api'

export default function QualificationPage() {
  const { linkSlug } = useParams()
  const [step, setStep] = useState(0)
  const [linkData, setLinkData] = useState(null)
  const [leadId, setLeadId] = useState(null)
  const [loading, setLoading] = useState(false)
  const [values, setValues] = useState({})

  useEffect(() => {
    api.get(`/public/q/${linkSlug}`).then(r => setLinkData(r.data))
  }, [linkSlug])

  const onNext = async () => {
    if (step === 4 && !leadId) {
      setLoading(true)
      const payload = {
        ...values,
        desiredPropertyValue: Number(values.desiredPropertyValue),
        availableOwnFunds: values.availableOwnFunds ? Number(values.availableOwnFunds) : null,
        grossFamilyIncome: values.grossFamilyIncome ? Number(values.grossFamilyIncome) : null,
        downPayment: values.downPayment ? Number(values.downPayment) : null,
        preApprovedCreditValue: values.preApprovedCreditValue ? Number(values.preApprovedCreditValue) : null,
        agencyId: linkData.agencyId,
        brokerId: linkData.brokerId
      }
      const response = await api.post('/public/leads', payload)
      setLeadId(response.data.leadId)
      setLoading(false)
    }

    setStep(prev => Math.min(prev + 1, 6))
  }

  const onUpload = async (type, file) => {
    if (!leadId || !file) return
    const data = new FormData()
    data.append('type', type)
    data.append('file', file)
    await api.post(`/public/leads/${leadId}/upload`, data)
  }

  const onChange = (field, value) => setValues(prev => ({ ...prev, [field]: value }))

  if (!linkData) return <div className="page">Carregando...</div>

  return (
    <main className="page">
      <header>
        <h1>{linkData.agencyName}</h1>
        <p>Atendimento com {linkData.brokerName}</p>
      </header>
      <ChatFlow step={step} values={values} onChange={onChange} onNext={onNext} loading={loading} onUpload={onUpload} />
    </main>
  )
}
