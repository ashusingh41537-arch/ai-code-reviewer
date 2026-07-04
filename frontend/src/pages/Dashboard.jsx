import React, { useState } from 'react'
import { reviewApi } from '../services/api'

const SAMPLE_CODE = `public class Calculator {
    public int divide(int a, int b) {
        return a / b;
    }

    public String getName(String name) {
        return name.toLowerCase();
    }
}
`

function SeverityBadge({ severity }) {
  const cls = `badge badge-${(severity || 'low').toLowerCase()}`
  return <span className={cls}>{severity}</span>
}

function IssueList({ title, issues, emptyText }) {
  return (
    <div className="issue-block">
      <h4>{title}</h4>
      {(!issues || issues.length === 0) ? (
        <p className="muted">{emptyText}</p>
      ) : (
        <ul className="issue-list">
          {issues.map((issue, i) => (
            <li key={i} className="issue-item">
              <div className="issue-header">
                <strong>{issue.title}</strong>
                <SeverityBadge severity={issue.severity} />
                {issue.line != null && <span className="line-tag">line {issue.line}</span>}
              </div>
              <p>{issue.description}</p>
              {issue.suggestion && <p className="suggestion">💡 {issue.suggestion}</p>}
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

export default function Dashboard() {
  const [code, setCode] = useState(SAMPLE_CODE)
  const [fileName, setFileName] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [result, setResult] = useState(null)

  const handleFileChange = async (e) => {
    const file = e.target.files[0]
    if (!file) return
    setFileName(file.name)
    const text = await file.text()
    setCode(text)
  }

  const handleAnalyze = async () => {
    setError('')
    setResult(null)
    if (!code.trim()) {
      setError('Please paste or upload some Java code first.')
      return
    }
    setLoading(true)
    try {
      const res = await reviewApi.analyze({ code, fileName: fileName || 'Snippet.java', language: 'java' })
      setResult(res.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to analyze code. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="dashboard">
      <h1>Code Review</h1>
      <p className="muted">Upload or paste Java code to get an AI-powered review: bugs, complexity, security, best practices and a refactor.</p>

      <div className="dashboard-grid">
        <div className="panel">
          <div className="panel-header">
            <h3>Your Code</h3>
            <label className="btn btn-outline btn-sm file-input-label">
              Upload .java file
              <input type="file" accept=".java,.txt" onChange={handleFileChange} hidden />
            </label>
          </div>
          {fileName && <p className="muted small">📄 {fileName}</p>}
          <textarea
            className="code-input"
            value={code}
            onChange={(e) => setCode(e.target.value)}
            spellCheck="false"
          />
          <button className="btn btn-primary" onClick={handleAnalyze} disabled={loading}>
            {loading ? 'Analyzing with AI...' : 'Run AI Review'}
          </button>
          {error && <div className="alert alert-error">{error}</div>}
        </div>

        <div className="panel">
          <h3>Review Results</h3>
          {!result && !loading && <p className="muted">Results will appear here after you run a review.</p>}
          {loading && <p className="muted">🤖 The AI is analyzing your code...</p>}

          {result && (
            <div className="results">
              <div className="scores">
                <div className="score-card">
                  <span className="score-label">Complexity</span>
                  <span className="score-value">{result.complexityScore}/10</span>
                </div>
                <div className="score-card">
                  <span className="score-label">Quality</span>
                  <span className="score-value">{result.qualityScore}/10</span>
                </div>
                <div className="score-card">
                  <span className="score-label">Bugs Found</span>
                  <span className="score-value">{result.bugs?.length || 0}</span>
                </div>
                <div className="score-card">
                  <span className="score-label">Security Issues</span>
                  <span className="score-value">{result.securityIssues?.length || 0}</span>
                </div>
              </div>

              <h4>Summary</h4>
              <p>{result.summary}</p>

              <IssueList title="🐛 Bugs" issues={result.bugs} emptyText="No bugs detected." />
              <IssueList title="🔒 Security Suggestions" issues={result.securityIssues} emptyText="No security issues detected." />

              <div className="issue-block">
                <h4>✅ Best Practices</h4>
                {(!result.bestPractices || result.bestPractices.length === 0) ? (
                  <p className="muted">No additional suggestions.</p>
                ) : (
                  <ul>
                    {result.bestPractices.map((tip, i) => <li key={i}>{tip}</li>)}
                  </ul>
                )}
              </div>

              <div className="issue-block">
                <h4>🔧 Refactored Code</h4>
                <pre className="code-output"><code>{result.refactoredCode}</code></pre>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
