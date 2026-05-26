import React, { useState } from 'react'
import { sendOtp, verifyOtp, unsubscribe, resubscribe, socialLogin } from '../api'
import Spinner from '../components/Spinner'
import { useToast } from '../components/ToastProvider'
import { useAuth } from '../components/AuthProvider'
import { Link } from 'react-router-dom'

export default function Login() {
  const [phone, setPhone] = useState('')
  const [otp, setOtp] = useState('')
  const [devOtp, setDevOtp] = useState('')
  const [socialForm, setSocialForm] = useState({ name: '', email: '', avatar: '' })
  const [message, setMessage] = useState('')
  const [messageType, setMessageType] = useState('')
  const [loading, setLoading] = useState(false)

  const { profile, isAuthenticated, loading: authLoading, login } = useAuth()
  const { showToast } = useToast()
  const actionInProgress = loading || authLoading

  function setStatus(text, type = 'success') {
    setMessage(text)
    setMessageType(type)
    showToast(text, type)
  }

  async function requestOtp(e) {
    e?.preventDefault()
    setLoading(true)
    try {
      const res = await sendOtp({ phoneNumber: phone })
      setDevOtp(res.devOtp || '')
      setStatus('OTP sent. Use the code shown for demo flow.')
    } catch (err) {
      setStatus('Failed to send OTP. Please check your phone number.', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function doVerify(e) {
    e?.preventDefault()
    setLoading(true)
    try {
      const res = await verifyOtp({ phoneNumber: phone, otp, deviceId: 'web-demo' })
      await login(res.token)
      setStatus('Verified successfully. Your session is active.')
      setOtp('')
    } catch (err) {
      setStatus('Verification failed. Try the OTP again or resend.', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function doSocial(provider) {
    setLoading(true)
    try {
      const email = socialForm.email || `demo.${provider.toLowerCase()}@mycaller.local`
      const name = socialForm.name || `${provider[0]}${provider.slice(1).toLowerCase()} User`
      const res = await socialLogin({
        provider,
        email,
        name,
        avatar: socialForm.avatar,
        providerUserId: `${provider.toLowerCase()}-${email}`
      })
      await login(res.token)
      setStatus(`${provider} login successful. Your session is active.`)
    } catch (err) {
      setStatus(`${provider} login failed.`, 'error')
    } finally {
      setLoading(false)
    }
  }

  async function doUnsubscribe() {
    setLoading(true)
    try {
      await unsubscribe()
      setStatus('You have been unsubscribed. You can resubscribe at any time.')
    } catch (err) {
      setStatus('Cannot unsubscribe right now. Please try again later.', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function doResubscribe() {
    setLoading(true)
    try {
      await resubscribe()
      setStatus('Subscription restored successfully.')
    } catch (err) {
      setStatus('Resubscription failed. Please try again.', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <section className="auth-shell">
        <div className="auth-panel">
          <div className="auth-heading-row">
            <div>
              <h2>Sign in</h2>
              <p className="muted">Choose a provider or verify your phone to restore your Mycaller session.</p>
            </div>
            <Link className="inline-action" to="/register">Create account</Link>
          </div>

          <div className="social-row">
            <button type="button" className="social-button" onClick={() => doSocial('GOOGLE')} disabled={actionInProgress}>
              <span className="social-mark google">G</span>
              Continue with Google
            </button>
            <button type="button" className="social-button" onClick={() => doSocial('FACEBOOK')} disabled={actionInProgress}>
              <span className="social-mark facebook">f</span>
              Continue with Facebook
            </button>
          </div>

          <div className="form-grid">
            <div>
              <label>Social email</label>
              <input value={socialForm.email} onChange={e => setSocialForm(f => ({ ...f, email: e.target.value }))} placeholder="jane@company.com" disabled={actionInProgress} />
            </div>
            <div>
              <label>Display name</label>
              <input value={socialForm.name} onChange={e => setSocialForm(f => ({ ...f, name: e.target.value }))} placeholder="Jane Mokoena" disabled={actionInProgress} />
            </div>
          </div>

          <label>Avatar URL</label>
          <input value={socialForm.avatar} onChange={e => setSocialForm(f => ({ ...f, avatar: e.target.value }))} placeholder="https://example.com/avatar.jpg" disabled={actionInProgress} />

          <div className="auth-divider"><span>or use phone OTP</span></div>

          <form onSubmit={requestOtp}>
            <label>Phone number</label>
            <input type="tel" value={phone} onChange={e => setPhone(e.target.value)} placeholder="+27820000001" disabled={actionInProgress} />
            <div className="row">
              <button type="submit" disabled={actionInProgress || !phone}>
                {loading ? <><Spinner size={14} /> Sending...</> : 'Send OTP'}
              </button>
            </div>
          </form>

          {devOtp && <div className="status success">Dev OTP: <strong>{devOtp}</strong></div>}

          <form onSubmit={doVerify} style={{ marginTop: 16 }}>
            <label>Enter OTP</label>
            <input type="text" value={otp} onChange={e => setOtp(e.target.value)} placeholder="123456" disabled={actionInProgress} />
            <div className="row">
              <button type="submit" disabled={actionInProgress || !otp}>
                {loading ? <><Spinner size={14} /> Verifying...</> : 'Verify OTP'}
              </button>
            </div>
          </form>
        </div>

        <aside className="auth-panel auth-status-panel">
          <h3>Session</h3>
          <p className="muted">The app keeps your session in a browser cookie and refreshes account data from the backend.</p>
          {authLoading ? (
            <div className="badge neutral">Checking session...</div>
          ) : isAuthenticated ? (
            <div className="badge success">Session active</div>
          ) : (
            <div className="badge warning">Session not active</div>
          )}

          {profile && (
            <div className="result">
              <p><strong>Name:</strong> {profile.name || 'Not set'}</p>
              <p><strong>Email:</strong> {profile.email || 'Not set'}</p>
              <p><strong>Phone:</strong> {profile.phoneNumber}</p>
              <p><strong>Provider:</strong> {profile.authProvider || 'PHONE'}</p>
              <p><strong>Device:</strong> {profile.deviceId || 'web-demo'}</p>
              <div className="row" style={{ marginTop: 8 }}>
                {profile.status === 'ACTIVE' ? (
                  <button type="button" className="secondary" onClick={doUnsubscribe} disabled={actionInProgress}>Unsubscribe</button>
                ) : (
                  <button type="button" onClick={doResubscribe} disabled={actionInProgress}>Resubscribe</button>
                )}
              </div>
            </div>
          )}

          {message && <div className={`status ${messageType === 'success' ? 'success' : messageType === 'error' ? 'error' : ''}`}>{message}</div>}
        </aside>
      </section>
    </div>
  )
}
