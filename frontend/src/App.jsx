import { Navigate, Route, Routes } from 'react-router-dom'
import QualificationPage from './pages/QualificationPage'
import DashboardPage from './pages/DashboardPage'
import AuthPage from './pages/AuthPage'

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<AuthPage />} />
      <Route path="/auth" element={<Navigate to="/" replace />} />
      <Route path="/q/:linkSlug" element={<QualificationPage />} />
      <Route path="/dashboard/broker/:brokerId" element={<DashboardPage mode="broker" />} />
      <Route path="/dashboard/agency/:agencyId" element={<DashboardPage mode="agency" />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
