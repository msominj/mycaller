import React, { useState } from 'react'
import { lookupCaller, postReport, postCallLog, blockNumber, unblockNumber, screenCaller } from '../api'
import { useToast } from '../components/ToastProvider'
import Spinner from '../components/Spinner'

export default function Lookup() {
  const [phone, setPhone] = useState('')
  const [result, setResult] = useState(null)
  const [category, setCategory] = useState('SPAM')
  const [notes, setNotes] = useState('')
  const [statusMessage, setStatusMessage] = useState('')
  const [statusType, setStatusType] = useState('')
  const { showToast, setLoading, isLoading } = useToast()

  async function doLookup(e) {
    e?.preventDefault()
    setStatusMessage('')
    setStatusType('')
    setLoading(true)
    if (!phone) {
      setStatusType('error')
      setStatusMessage('Please enter a phone number.')
      showToast('Please enter a phone number.', 'error')
      setLoading(false)
      return
    }

    try {
      const res = await lookupCaller(phone)
      const old = JSON.parse(localStorage.getItem('lookupHistory') || '[]')
      old.push({ phone, callerName: res.callerName, spamScore: res.spamScore, timestamp: new Date().toISOString() })
      localStorage.setItem('lookupHistory', JSON.stringify(old.slice(-50)))
      setResult(res)
      setStatusType('success')
      setStatusMessage('Lookup completed successfully.')
      showToast('Lookup completed successfully.', 'success')
    } catch (err) {
      setStatusType('error')
      setStatusMessage('Lookup failed. Please verify the number or try again.')
      showToast('Lookup failed. Please verify the number or try again.', 'error')
      setResult(null)
    } finally {
      setLoading(false)
    }
  }

  async function doScreen() {
    setStatusMessage('')
    setStatusType('')
    setLoading(true)
    if (!phone) {
      setStatusType('error')
      setStatusMessage('Please enter a phone number.')
      showToast('Please enter a phone number.', 'error')
      setLoading(false)
      return
    }

    try {
      const res = await screenCaller({ phoneNumber: phone, autoBlock: true, autoBlockThreshold: 85 })
      setResult(res.caller)
      setStatusType(res.autoBlocked ? 'error' : 'success')
      setStatusMessage(`${res.action}: ${res.policyReason}`)
      showToast(res.autoBlocked ? 'Caller auto-blocked by policy.' : 'Caller screened by policy.', res.autoBlocked ? 'error' : 'success')
    } catch (err) {
      setStatusType('error')
      setStatusMessage('Policy screen failed. Please try again.')
      showToast('Policy screen failed. Please try again.', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function doReport(e) {
    e?.preventDefault()
    setStatusMessage('')
    setStatusType('')
    setLoading(true)
    if (!phone) {
      setStatusType('error')
      setStatusMessage('Enter the phone number you want to report.')
      showToast('Enter the phone number you want to report.', 'error')
      setLoading(false)
      return
    }

    try {
      await postReport({ phoneNumber: phone, category, notes })
      setStatusType('success')
      setStatusMessage('Report submitted successfully. Thank you for contributing.')
      showToast('Report submitted successfully. Thank you for contributing.', 'success')
      setNotes('')
    } catch (err) {
      setStatusType('error')
      setStatusMessage('Report failed. Please try again in a moment.')
      showToast('Report failed. Please try again in a moment.', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function doBlock() {
    if (!result) return
    setStatusMessage('')
    setStatusType('')
    setLoading(true)
    try {
      await blockNumber({ phoneNumber: result.phoneNumber })
      setResult({ ...result, blocked: true })
      setStatusType('success')
      setStatusMessage('Number added to your blocklist.')
      showToast('Number added to your blocklist.', 'success')
    } catch (err) {
      setStatusType('error')
      setStatusMessage('Unable to block this caller. Please try again.')
      showToast('Unable to block this caller. Please try again.', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function doUnblock() {
    if (!result) return
    setStatusMessage('')
    setStatusType('')
    setLoading(true)
    try {
      await unblockNumber(result.phoneNumber)
      setResult({ ...result, blocked: false })
      setStatusType('success')
      setStatusMessage('Number removed from your blocklist.')
      showToast('Number removed from your blocklist.', 'success')
    } catch (err) {
      setStatusType('error')
      setStatusMessage('Unable to unblock this caller. Please try again.')
      showToast('Unable to unblock this caller. Please try again.', 'error')
    } finally {
      setLoading(false)
    }
  }

  function logCall(number) {
    const callerName = result?.callerName || 'Unknown'
    const entry = {
      phone: number,
      callerName,
      timestamp: new Date().toISOString(),
      direction: 'Outgoing',
      source: 'Web Dialer'
    }
    // Try to persist server-side; fall back to localStorage
    setLoading(true)
    postCallLog({ phoneNumber: entry.phone, callerName: entry.callerName, direction: entry.direction, source: entry.source, timestamp: entry.timestamp })
      .then(() => {
        showToast('Call logged successfully.', 'success')
      })
      .catch(() => {
        const callLogs = JSON.parse(localStorage.getItem('callLogs') || '[]')
        localStorage.setItem('callLogs', JSON.stringify([entry, ...callLogs].slice(0, 100)))
        showToast('Call saved locally (offline). It will be migrated after login.', 'error')
      })
      .finally(() => setLoading(false))
  }

  function placeCall() {
    const target = result?.phoneNumber || phone
    if (!target) {
      setStatusType('error')
      setStatusMessage('Enter a number before placing a call.')
      showToast('Enter a number before placing a call.', 'error')
      return
    }

    if (result?.blocked) {
      setStatusType('error')
      setStatusMessage('This number is blocked. Unblock before placing a call.')
      showToast('This number is blocked. Unblock before placing a call.', 'error')
      return
    }

    logCall(target)
    setStatusType('success')
    setStatusMessage(`Calling ${target}...`)
    showToast(`Calling ${target}...`, 'success')
    window.location.href = `tel:${target}`
  }

  return (
    <div>
      <section className="card">
        <div className="hero">
          <h2>Intelligent Caller Lookup</h2>
          <p>Search any incoming number and receive real-time risk signals, business identity, and community reports.</p>
        </div>

        <form onSubmit={doLookup} className="form-grid">
          <div>
            <label>Phone number</label>
            <input value={phone} onChange={e => setPhone(e.target.value)} placeholder="+27110000001" />
          </div>

          <div>
            <label>Quick action</label>
            <button type="button" className="secondary" onClick={() => { setPhone('+27110000001'); setTimeout(() => doLookup(), 0) }}>Lookup Acme Demo</button>
          </div>
        </form>

        <div className="row">
          <button type="button" className="secondary" onClick={doScreen} disabled={isLoading || !phone}>Enterprise Screen</button>
        </div>

        {statusMessage && <div className={`status ${statusType === 'success' ? 'success' : statusType === 'error' ? 'error' : ''}`}>{statusMessage}</div>}

        {isLoading && <div style={{ marginTop: 12 }}><Spinner size={18} /></div>}

        {result && (
          <div className="result">
            <div className="panel-grid">
              <div className="metric-card">
                <h4>{result.callerName || 'Unknown Caller'}</h4>
                <strong>{result.businessName || 'No business match'}</strong>
                <p>{result.recommendation || 'No recommendation available.'}</p>
              </div>
              <div className="metric-card">
                <h4>Trust Score</h4>
                <strong>{result.spamScore ?? 0}/100</strong>
                <p>Community and network signals combine to rate this caller.</p>
              </div>
              <div className="metric-card">
                <h4>Risk Profile</h4>
                <strong>{result.riskLevel || 'NONE'}</strong>
                <p>{result.blocked ? 'This caller is blocked by your policy.' : 'Follow the recommendation to manage the call.'}</p>
              </div>
            </div>

            {result.blocked ? (
              <div className="status error">This number is blocked. Unblock it to allow outgoing calls.</div>
            ) : result.riskLevel === 'HIGH' ? (
              <div className="status warning">High risk detected. Blocking this caller is recommended.</div>
            ) : null}

            <div className="row" style={{ gap: '10px', flexWrap: 'wrap' }}>
              <button type="button" onClick={placeCall} disabled={isLoading || result.blocked}>{isLoading ? 'Calling...' : 'Call Number'}</button>
              <button type="button" className="secondary" disabled={isLoading || !result} onClick={() => { setPhone(result.phoneNumber || phone); placeCall() }}>{isLoading ? 'Calling...' : 'Dial from result'}</button>
              {result.blocked ? (
                <button type="button" className="secondary" onClick={doUnblock} disabled={isLoading}>Unblock Number</button>
              ) : (
                <button type="button" className="danger" onClick={doBlock} disabled={isLoading}>Block Number</button>
              )}
            </div>
          </div>
        )}
      </section>

      <section className="card">
        <h2>Mark a Caller</h2>
        <p className="muted">Add quality signals and help other users avoid spam, fraud, and robocalls.</p>

        <form onSubmit={doReport}>
          <label>Category</label>
          <select value={category} onChange={e => setCategory(e.target.value)}>
            <option value="SPAM">SPAM</option>
            <option value="FRAUD">FRAUD</option>
            <option value="LEGIT">LEGIT</option>
            <option value="ROBOCALL">ROBOCALL</option>
          </select>

          <label>Notes (optional)</label>
          <textarea value={notes} onChange={e => setNotes(e.target.value)} placeholder="Add details that help other users." />

          <div className="row">
            <button type="submit">Submit Report</button>
          </div>
        </form>
      </section>
      {/* provider renders Toast */}
    </div>
  )
}
