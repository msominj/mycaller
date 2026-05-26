import React, { useEffect, useState } from 'react'
import { getCallLogs } from '../api'
import { useToast } from '../components/ToastProvider'
import Spinner from '../components/Spinner'

function formatDate(timestamp) {
  if (!timestamp) return 'Unknown'
  return new Date(timestamp).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })
}

export default function CallLogs() {
  const [logs, setLogs] = useState([])
  const { showToast, setLoading, isLoading } = useToast()

  useEffect(() => {
    // Try to load server-side logs when available, otherwise fallback to localStorage
    setLoading(true)
    getCallLogs().then(serverLogs => {
      if (Array.isArray(serverLogs) && serverLogs.length > 0) {
        setLogs(serverLogs.map(l => ({
          phone: l.phoneNumber,
          callerName: l.callerName,
          timestamp: l.timestamp,
          direction: l.direction,
          source: l.source
        })))
        return
      }
      const existing = JSON.parse(localStorage.getItem('callLogs') || '[]')
      setLogs(existing)
    }).catch(() => {
      const existing = JSON.parse(localStorage.getItem('callLogs') || '[]')
      setLogs(existing)
    }).finally(()=> setLoading(false))
  }, [])

  function redial(number) {
    if (!number) return
    window.location.href = `tel:${number}`
  }

  function clearLogs() {
    localStorage.removeItem('callLogs')
    setLogs([])
    showToast('Call history cleared.', 'success')
  }

  const totalCalls = logs.length
  const recentCalls = logs.filter(entry => {
    const ts = new Date(entry.timestamp)
    const delta = Date.now() - ts.getTime()
    return delta <= 1000 * 60 * 60 * 24
  }).length

  return (
    <div>
      <section className="card">
        <div className="hero">
          <h2>Call Logs</h2>
          <p>Review outgoing call activity from your app and quickly redial numbers from the session history.</p>
        </div>

        <div className="metric-grid">
          <div className="metric-card">
            <h4>Total calls</h4>
            <strong>{totalCalls}</strong>
            <p>Calls made from this session.</p>
          </div>
          <div className="metric-card">
            <h4>Last 24h</h4>
            <strong>{recentCalls}</strong>
            <p>Recent outgoing calls.</p>
          </div>
          <div className="metric-card">
            <h4>Action</h4>
            <button type="button" className="secondary" onClick={clearLogs}>Clear history</button>
          </div>
        </div>
      </section>

      <section className="card">
        <h3>Recent Call Activity</h3>
        {isLoading ? (
          <div style={{padding:20}}><Spinner size={22} /></div>
        ) : logs.length === 0 ? (
          <div className="status">No call history yet. Place a call from the Lookup page to begin logging activity.</div>
        ) : (
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Time</th>
                  <th>Phone</th>
                  <th>Caller</th>
                  <th>Direction</th>
                  <th>Source</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {logs.map((entry, idx) => (
                  <tr key={`${entry.phone}-${idx}-${entry.timestamp}`}>
                    <td>{formatDate(entry.timestamp)}</td>
                    <td>{entry.phone}</td>
                    <td>{entry.callerName || 'Unknown'}</td>
                    <td>{entry.direction}</td>
                    <td>{entry.source}</td>
                    <td>
                      <button type="button" className="secondary" onClick={() => redial(entry.phone)}>Redial</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
      {/* provider renders Toast */}
    </div>
  )
}
