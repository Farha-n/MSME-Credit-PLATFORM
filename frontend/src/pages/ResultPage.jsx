import { useEffect, useState } from 'react'
import api from '../api/client'

function ResultPage() {
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const loanId = localStorage.getItem('lastLoanId')
    if (!loanId) {
      setError('No evaluated loan found yet')
      return
    }

    api.get(`/api/loans/${loanId}/decision`)
      .then((res) => setResult(res.data.data))
      .catch((err) => setError(err?.response?.data?.message || 'Failed to load result'))
  }, [])

  return (
    <section className="card">
      <h2>Decision Dashboard</h2>
      {error && <p className="error">{error}</p>}
      {result && (
        <div className="result-grid">
          <p><strong>Loan ID:</strong> {result.loanApplicationId}</p>
          <p><strong>Credit Score:</strong> {result.score}</p>
          <p><strong>Risk Category:</strong> {result.riskCategory}</p>
          <p><strong>Decision:</strong> {result.outcome}</p>
          <p><strong>Reason Code:</strong> {result.reasonCode}</p>
          <p><strong>Notes:</strong> {result.notes}</p>
        </div>
      )}
    </section>
  )
}

export default ResultPage
