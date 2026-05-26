import React, { useEffect, useState } from 'react'
import { unsubscribe, resubscribe, getProfile } from '../api'

export default function Subscription() {
  const [message, setMessage] = useState('')
  const [messageType, setMessageType] = useState('')
  const [profile, setProfile] = useState(null)

  useEffect(() => {
    getProfile().then(setProfile).catch(() => setProfile(null))
  }, [])

  async function doUnsubscribe(e) {
    e?.preventDefault()
    setMessage('')
    setMessageType('')
    try {
      await unsubscribe()
      setMessage('You are now unsubscribed. Your access will be limited until you resubscribe.')
      setMessageType('success')
      setProfile(prev => prev ? { ...prev, status: 'INACTIVE' } : prev)
    } catch (err) {
      setMessage('Unsubscribe failed. Try again later.')
      setMessageType('error')
    }
  }

  async function doResubscribe(e) {
    e?.preventDefault()
    setMessage('')
    setMessageType('')
    try {
      await resubscribe()
      setMessage('Subscription restored. You can continue using the service.')
      setMessageType('success')
      setProfile(prev => prev ? { ...prev, status: 'ACTIVE' } : prev)
    } catch (err) {
      setMessage('Resubscribe failed. Please try again.')
      setMessageType('error')
    }
  }

  return (
    <div>
      <section className="card">
        <div className="hero">
          <h2>Subscription Controls</h2>
          <p>Manage your free subscription model while preserving enterprise-grade controls and user consent.</p>
        </div>

        <div className="result">
          <p><strong>Current tier:</strong> Free usage model</p>
          <p><strong>Account status:</strong> {profile?.status || 'Not signed in'}</p>
          <p className="muted">Use the toggles below to control whether your account remains active in the demo.</p>
        </div>

        <div className="row">
          <button onClick={doUnsubscribe} className="secondary">Unsubscribe</button>
          <button onClick={doResubscribe}>Resubscribe</button>
        </div>

        {message && <div className={`status ${messageType === 'success' ? 'success' : messageType === 'error' ? 'error' : ''}`}>{message}</div>}
      </section>
    </div>
  )
}
