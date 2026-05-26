import React, { useState } from 'react'
import { sendConsent } from '../api'

export default function Consent() {
  const [granted, setGranted] = useState(false)
  const [message, setMessage] = useState('')
  const [messageType, setMessageType] = useState('')

  async function saveConsent(e) {
    e?.preventDefault()
    setMessage('')
    setMessageType('')
    try {
      await sendConsent({ granted })
      setMessage('Consent preference saved successfully.')
      setMessageType('success')
    } catch (err) {
      setMessage('Failed to save consent preferences.')
      setMessageType('error')
    }
  }

  return (
    <div>
      <section className="card">
        <div className="hero">
          <h2>Contact Contribution Consent</h2>
          <p>Control whether the app can contribute anonymized contact signal data to improve caller reputation coverage.</p>
        </div>

        <form onSubmit={saveConsent}>
          <label style={{ display: 'grid', gap: '10px', marginTop: '18px' }}>
            <span style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
              <input type="checkbox" checked={granted} onChange={e => setGranted(e.target.checked)} />
              I grant permission for secure contact contribution.
            </span>
          </label>

          <p className="muted">This demo uses a simple consent flow. In production, data would be hashed and protected before submission.</p>

          <div className="row">
            <button type="submit">Save Consent</button>
          </div>
        </form>

        {message && <div className={`status ${messageType === 'success' ? 'success' : messageType === 'error' ? 'error' : ''}`}>{message}</div>}
      </section>
    </div>
  )
}
