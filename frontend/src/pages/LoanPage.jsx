import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/client'

function LoanPage() {
  const [form, setForm] = useState({ requestedAmount: '', tenureMonths: 12, purpose: '' })
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setMessage('')
    const profileId = localStorage.getItem('msmeProfileId')
    if (!profileId) {
      setError('Create MSME profile first')
      return
    }
    setLoading(true)
    try {
      const create = await api.post('/api/loans', {
        msmeProfileId: Number(profileId),
        requestedAmount: Number(form.requestedAmount),
        tenureMonths: Number(form.tenureMonths),
        purpose: form.purpose,
      })
      const loanId = create.data.data.id
      localStorage.setItem('lastLoanId', loanId)

      await api.post(`/api/loans/${loanId}/evaluate`)
      setMessage('Loan created and evaluated')
      navigate('/results')
    } catch (err) {
      setError(err?.response?.data?.message || 'Loan request failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="card">
      <h2>Loan Application</h2>
      <form onSubmit={submit}>
        <label>Requested Amount</label>
        <input type="number" min="1000" value={form.requestedAmount} onChange={(e) => setForm({ ...form, requestedAmount: e.target.value })} required />

        <label>Tenure (Months)</label>
        <input type="number" min="1" value={form.tenureMonths} onChange={(e) => setForm({ ...form, tenureMonths: e.target.value })} required />

        <label>Purpose</label>
        <input value={form.purpose} onChange={(e) => setForm({ ...form, purpose: e.target.value })} required />

        {message && <p className="success">{message}</p>}
        {error && <p className="error">{error}</p>}

        <button type="submit" disabled={loading}>
          {loading ? 'Processing...' : 'Submit + Evaluate'}
        </button>
      </form>
    </section>
  )
}

export default LoanPage
