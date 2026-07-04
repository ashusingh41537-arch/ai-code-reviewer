import React, { useEffect, useState } from 'react'
import { userApi } from '../services/api'
import { useAuth } from '../context/AuthContext'

function initials(name) {
  if (!name) return '?'
  return name.trim().charAt(0).toUpperCase()
}

function formatDate(dateStr) {
  if (!dateStr) return '—'
  return new Date(dateStr).toLocaleDateString(undefined, {
    year: 'numeric', month: 'long', day: 'numeric'
  })
}

export default function Profile() {
  const { user } = useAuth()
  const [profile, setProfile] = useState(null)
  const [form, setForm] = useState({ fullName: '', email: '', currentPassword: '', newPassword: '' })
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    userApi.getProfile()
      .then((res) => {
        setProfile(res.data)
        setForm((f) => ({ ...f, fullName: res.data.fullName || '', email: res.data.email || '' }))
      })
      .finally(() => setLoading(false))
  }, [])

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const handleSubmit = async (e) => {
    e.preventDefault()
    setMessage('')
    setError('')
    setSaving(true)
    try {
      const res = await userApi.updateProfile(form)
      setProfile(res.data)
      setMessage('Profile updated successfully.')
      setForm((f) => ({ ...f, currentPassword: '', newPassword: '' }))
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update profile.')
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <div className="page-center">Loading profile...</div>

  return (
    <div className="dashboard profile-page">
      <h1>My Profile</h1>
      <p className="muted">Manage your account details and security settings.</p>

      {/* Hero header */}
      <div className="profile-hero">
        <div className="avatar avatar-lg">{initials(profile?.fullName || profile?.username)}</div>
        <div className="profile-hero-info">
          <h2>{profile?.fullName || profile?.username}</h2>
          <p className="profile-username">@{profile?.username}</p>
          <p className="profile-email">{profile?.email}</p>
          {profile?.role && <span className="role-badge">{profile.role}</span>}
        </div>
      </div>

      {/* Stat cards */}
      <div className="profile-stats">
        <div className="stat-card">
          <span className="stat-icon">📅</span>
          <div>
            <span className="stat-label">Member Since</span>
            <span className="stat-value">{formatDate(profile?.createdAt)}</span>
          </div>
        </div>
        <div className="stat-card">
          <span className="stat-icon">🧾</span>
          <div>
            <span className="stat-label">Total Reviews Run</span>
            <span className="stat-value">{profile?.totalReviews ?? 0}</span>
          </div>
        </div>
        <div className="stat-card">
          <span className="stat-icon">🛡️</span>
          <div>
            <span className="stat-label">Account Role</span>
            <span className="stat-value">{profile?.role || 'USER'}</span>
          </div>
        </div>
      </div>

      {(message || error) && (
        <div style={{ maxWidth: 640 }}>
          {message && <div className="alert alert-success">{message}</div>}
          {error && <div className="alert alert-error">{error}</div>}
        </div>
      )}

      <div className="profile-grid">
        {/* Account details */}
        <form className="panel" onSubmit={handleSubmit}>
          <h3 className="section-title">Account Details</h3>
          <p className="muted small">Update your name and email address.</p>

          <label>Full Name</label>
          <input type="text" name="fullName" value={form.fullName} onChange={handleChange} placeholder="Your full name" />

          <label>Email</label>
          <input type="email" name="email" value={form.email} onChange={handleChange} placeholder="you@example.com" />

          <hr />

          <h3 className="section-title">Security</h3>
          <p className="muted small">Leave blank to keep your current password.</p>

          <label>Current Password</label>
          <input type="password" name="currentPassword" value={form.currentPassword} onChange={handleChange} placeholder="••••••••" />

          <label>New Password</label>
          <input type="password" name="newPassword" value={form.newPassword} onChange={handleChange} placeholder="••••••••" />

          <button className="btn btn-primary" type="submit" disabled={saving} style={{ marginTop: 20 }}>
            {saving ? 'Saving...' : 'Save Changes'}
          </button>
        </form>

        {/* Summary side panel */}
        <div className="panel profile-summary-panel">
          <h3 className="section-title">Quick Summary</h3>
          <ul className="summary-list">
            <li>
              <span className="summary-key">Username</span>
              <span className="summary-val">{profile?.username}</span>
            </li>
            <li>
              <span className="summary-key">Full Name</span>
              <span className="summary-val">{profile?.fullName || '—'}</span>
            </li>
            <li>
              <span className="summary-key">Email</span>
              <span className="summary-val">{profile?.email}</span>
            </li>
            <li>
              <span className="summary-key">Role</span>
              <span className="summary-val">{profile?.role || 'USER'}</span>
            </li>
            <li>
              <span className="summary-key">Joined</span>
              <span className="summary-val">{formatDate(profile?.createdAt)}</span>
            </li>
            <li>
              <span className="summary-key">Reviews Run</span>
              <span className="summary-val">{profile?.totalReviews ?? 0}</span>
            </li>
          </ul>
        </div>
      </div>
    </div>
  )
}