import React, { useState } from 'react'
import { register, socialLogin } from '../api'
import { useToast } from '../components/ToastProvider'
import { useAuth } from '../components/AuthProvider'
import { Link, useNavigate } from 'react-router-dom'
import Spinner from '../components/Spinner'

export default function Register() {
  const { showToast } = useToast()
  const { login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '', avatar: '', company: '', role: '' })
  const [loading, setLoading] = useState(false)

  function handleChange(e) {
    setForm(f => ({ ...f, [e.target.name]: e.target.value }))
  }

  const previewName = form.name || 'New Mycaller User'
  const initials = previewName
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map(part => part[0]?.toUpperCase())
    .join('') || 'MU'

  async function completeAuth(response) {
    await login(response.token)
    showToast('Account ready. Your session is active.', 'success')
    navigate('/profile')
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setLoading(true)
    try {
      const response = await register(form)
      await completeAuth(response)
    } catch (e) {
      showToast('Registration failed. Check the details and try again.', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function handleSocial(provider) {
    setLoading(true)
    try {
      const email = form.email || `demo.${provider.toLowerCase()}@mycaller.local`
      const name = form.name || `${provider[0]}${provider.slice(1).toLowerCase()} User`
      const response = await socialLogin({
        provider,
        email,
        name,
        avatar: form.avatar,
        providerUserId: `${provider.toLowerCase()}-${email}`
      })
      await completeAuth(response)
    } catch (e) {
      showToast(`${provider} registration failed.`, 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <section className="auth-shell">
        <div className="auth-panel auth-intro">
          <h2>Create your Mycaller account</h2>
          <p>Set up caller protection, shared blocklists, spam reporting, and account recovery in one profile.</p>
          <Link className="inline-action inverse" to="/login">Already have an account?</Link>
          <div className="auth-checklist">
            <span>Persistent session cookie</span>
            <span>Social or email registration</span>
            <span>Profile and avatar management</span>
          </div>
          <div className="register-preview">
            <div className="preview-avatar">
              {form.avatar ? <img src={form.avatar} alt="" onError={event => { event.currentTarget.style.display = 'none' }} /> : <span>{initials}</span>}
            </div>
            <div>
              <strong>{previewName}</strong>
              <span>{form.email || 'email@company.com'}</span>
              <small>{form.company || 'Company'} · {form.role || 'Role'}</small>
            </div>
          </div>
        </div>

        <div className="auth-panel">
          <div className="auth-heading-row">
            <div>
              <h2>Sign up</h2>
              <p className="muted">Use a provider or create a managed email account.</p>
            </div>
          </div>

          <div className="social-row">
            <button type="button" className="social-button" onClick={() => handleSocial('GOOGLE')} disabled={loading}>
              <span className="social-mark google">G</span>
              Continue with Google
            </button>
            <button type="button" className="social-button" onClick={() => handleSocial('FACEBOOK')} disabled={loading}>
              <span className="social-mark facebook">f</span>
              Continue with Facebook
            </button>
          </div>

          <div className="auth-divider"><span>or use email</span></div>

          <form onSubmit={handleSubmit} className="settings-form">
            <label>Full name</label>
            <input name="name" value={form.name} onChange={handleChange} placeholder="Jane Mokoena" required />

            <label>Email address</label>
            <input name="email" type="email" value={form.email} onChange={handleChange} placeholder="jane@company.com" required />

            <label>Password</label>
            <input name="password" type="password" value={form.password} onChange={handleChange} placeholder="Minimum 8 characters" required />

            <div className="form-grid">
              <div>
                <label>Company</label>
                <input name="company" value={form.company} onChange={handleChange} placeholder="Acme Telecom" />
              </div>
              <div>
                <label>Role</label>
                <input name="role" value={form.role} onChange={handleChange} placeholder="Security analyst" />
              </div>
            </div>

            <label>Avatar URL</label>
            <input name="avatar" value={form.avatar} onChange={handleChange} placeholder="https://example.com/avatar.jpg" />

            <div className="row">
              <button type="submit" disabled={loading}>
                {loading ? <><Spinner size={14} /> Creating...</> : 'Create Account'}
              </button>
            </div>
          </form>
        </div>
      </section>
    </div>
  )
}
