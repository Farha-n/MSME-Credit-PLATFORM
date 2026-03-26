import { useState } from 'react'
import api from '../api/client'

function TransactionPage() {
  const [form, setForm] = useState({ amount: '', type: 'CREDIT', date: '' })
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const submit = async (e) => {
    e.preventDefault()
    setMessage('')
    setError('')
    const profileId = localStorage.getItem('msmeProfileId')
    if (!profileId) {
      setError('Create MSME profile first')
      return
    }
    try {
      await api.post('/api/transactions', {
        msmeProfileId: Number(profileId),
        amount: Number(form.amount),
        type: form.type,
        date: form.date,
      })
      setMessage('Transaction added')
      setForm({ amount: '', type: 'CREDIT', date: '' })
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to add transaction')
    }
  }

  return (
    <section className="card">
      <h2>Transaction Entry</h2>
      <form onSubmit={submit}>
        <label>Amount</label>
        <input type="number" min="1" value={form.amount} onChange={(e) => setForm({ ...form, amount: e.target.value })} required />

        <label>Type</label>
        <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
          <option value="CREDIT">Credit</option>
          <option value="DEBIT">Debit</option>
        </select>

        <label>Date</label>
        <input type="date" value={form.date} onChange={(e) => setForm({ ...form, date: e.target.value })} required />

        {message && <p className="success">{message}</p>}
        {error && <p className="error">{error}</p>}

        <button type="submit">Add Transaction</button>
      </form>
    </section>
  )
}

export default TransactionPage
