import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import api from '../services/api'
import LeadTable from '../components/LeadTable'

export default function DashboardPage({ mode }) {
  const params = useParams()
  const id = mode === 'broker' ? params.brokerId : params.agencyId
  const [data, setData] = useState(null)

  useEffect(() => {
    api.get(`/dashboard/${mode}/${id}`).then(r => setData(r.data))
  }, [mode, id])

  if (!data) return <div className="page">Carregando dashboard...</div>

  return (
    <main className="page dashboard">
      <h1>Dashboard {mode === 'broker' ? 'Corretor' : 'Imobiliária'}</h1>
      <div className="stats">
        <div><strong>{data.totalLeads}</strong><span>Total de leads</span></div>
        <div><strong>{data.highQualityLeads}</strong><span>Leads HIGH</span></div>
        {'completionRate' in data && <div><strong>{data.completionRate.toFixed(1)}%</strong><span>Taxa de conclusão</span></div>}
      </div>
      <LeadTable leads={data.leads || []} />
    </main>
  )
}
