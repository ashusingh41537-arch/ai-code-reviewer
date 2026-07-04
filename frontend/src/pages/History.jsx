import React, { useEffect, useState } from 'react'
import { reviewApi } from '../services/api'

export default function History() {
  const [reviews, setReviews] = useState([])
  const [selected, setSelected] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    reviewApi.history()
      .then((res) => setReviews(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load history.'))
      .finally(() => setLoading(false))
  }, [])

  return (
    <div className="dashboard">
      <h1>Review History</h1>
      {loading && <p className="muted">Loading...</p>}
      {error && <div className="alert alert-error">{error}</div>}

      {!loading && reviews.length === 0 && (
        <p className="muted">You haven't run any reviews yet. Go to the Dashboard to analyze some code.</p>
      )}

      <div className="dashboard-grid">
        <div className="panel">
          <h3>Past Reviews</h3>
          <ul className="history-list">
            {reviews.map((r) => (
              <li
                key={r.id}
                className={`history-item ${selected?.id === r.id ? 'active' : ''}`}
                onClick={() => setSelected(r)}
              >
                <strong>{r.fileName || 'Untitled'}</strong>
                <span className="muted small">{new Date(r.createdAt).toLocaleString()}</span>
                <span className="badge badge-medium">Q:{r.qualityScore} C:{r.complexityScore}</span>
              </li>
            ))}
          </ul>
        </div>

        <div className="panel">
          <h3>Details</h3>
          {!selected && <p className="muted">Select a review from the left to see full details.</p>}
          {selected && (
            <div className="results">
              <h4>Summary</h4>
              <p>{selected.summary}</p>
              <h4>🐛 Bugs ({selected.bugs?.length || 0})</h4>
              <ul>{selected.bugs?.map((b, i) => <li key={i}>{b.title} — {b.severity}</li>)}</ul>
              <h4>🔒 Security Issues ({selected.securityIssues?.length || 0})</h4>
              <ul>{selected.securityIssues?.map((s, i) => <li key={i}>{s.title} — {s.severity}</li>)}</ul>
              <h4>🔧 Refactored Code</h4>
              <pre className="code-output"><code>{selected.refactoredCode}</code></pre>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
