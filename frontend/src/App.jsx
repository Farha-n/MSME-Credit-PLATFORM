import { Navigate, Route, Routes } from 'react-router-dom'
import './App.css'
import { useAuth } from './context/AuthContext'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import LoginRegisterPage from './pages/LoginRegisterPage'
import LoanPage from './pages/LoanPage'
import ProfilePage from './pages/ProfilePage'
import ResultPage from './pages/ResultPage'
import TransactionPage from './pages/TransactionPage'

function App() {
  const { token } = useAuth()

  return (
    <Routes>
      <Route path="/auth" element={<LoginRegisterPage />} />

      <Route
        path="/"
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to="/profile" replace />} />
        <Route path="profile" element={<ProfilePage />} />
        <Route path="transactions" element={<TransactionPage />} />
        <Route path="loan" element={<LoanPage />} />
        <Route path="results" element={<ResultPage />} />
      </Route>

      <Route
        path="*"
        element={<Navigate to={token ? '/profile' : '/auth'} replace />}
      />
    </Routes>
  )
}

export default App
