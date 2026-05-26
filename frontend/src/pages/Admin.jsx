import React, { useEffect, useState } from 'react'
import { getProfile, getTopSpamNumbers, getSpamOverview, getBlockedNumbers, postReport, unblockNumber } from '../api'

export default function Admin() {
  const [profile, setProfile] = useState(null)
  const [topSpam, setTopSpam] = useState([])
  const [spamOverview, setSpamOverview] = useState(null)
  const [blockedNumbers, setBlockedNumbers] = useState([])
  const [lookupHistory, setLookupHistory] = useState([])
  const [callLogsCount, setCallLogsCount] = useState(0)
  const [reportPhone, setReportPhone] = useState('')
  const [reportCategory, setReportCategory] = useState('SPAM')
  const [reportNotes, setReportNotes] = useState('')
  const [message, setMessage] = useState('')
  const [messageType, setMessageType] = useState('')
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')

  useEffect(() => {
    const timeout = setTimeout(() => {
      setLoading(false)
      setLoadError('Admin dashboard load timed out. Please refresh or check the backend.')
    }, 60000)

    Promise.allSettled([
      getProfile().then(setProfile),
      getTopSpamNumbers().then(setTopSpam),
      getSpamOverview().then(setSpamOverview),
      getBlockedNumbers().then(setBlockedNumbers)
    ]).then(results => {
      clearTimeout(timeout)
      const hasError = results.some(r => r.status === 'rejected')
      if (hasError) {
        setLoadError('Admin dashboard data failed to load. Please refresh.')
      }
      setLoading(false)
    })

    setLookupHistory(JSON.parse(localStorage.getItem('lookupHistory') || '[]').slice(-10).reverse())
    setCallLogsCount(JSON.parse(localStorage.getItem('callLogs') || '[]').length)
  }, [])

  async function doReport(e) {
    e?.preventDefault()
    setMessage('')
    setMessageType('')
    try {
      await postReport({ phoneNumber: reportPhone, category: reportCategory, notes: reportNotes })
      setMessage('Report submitted successfully.')
      setMessageType('success')
      setReportPhone('')
      setReportNotes('')
    } catch (err) {
      setMessage('Unable to submit report. Please retry later.')
      setMessageType('error')
    }
  }

  async function doAuditUnblock(phoneNumber) {
    setMessage('')
    setMessageType('')
    try {
      await unblockNumber(phoneNumber)
      setBlockedNumbers(prev => prev.filter(item => item.phoneNumber !== phoneNumber))
      setMessage(`Unblocked ${phoneNumber}.`)
      setMessageType('success')
    } catch (err) {
      setMessage('Unable to unblock this number. Please retry.')
      setMessageType('error')
    }
  }

  function getHeatRegions(spamData) {
    const regionMap = [
      { id: 'na', label: 'North America', prefixes: ['1'] },
      { id: 'eu', label: 'Europe', prefixes: ['44', '49', '33', '39', '34', '7'] },
      { id: 'af', label: 'Africa', prefixes: ['27', '234', '20', '254', '263'] },
      { id: 'as', label: 'Asia Pacific', prefixes: ['91', '86', '81', '61', '65', '82'] },
      { id: 'la', label: 'Latin America', prefixes: ['55', '52', '54', '57'] },
      { id: 'ot', label: 'Other', prefixes: [] }
    ]

    const counts = regionMap.reduce((acc, region) => ({ ...acc, [region.id]: 0 }), {})
    spamData.forEach(item => {
      const digits = (item.phoneNumber || '').replace(/\D/g, '')
      const region = regionMap.find(r => r.prefixes.some(prefix => digits.startsWith(prefix))) || regionMap.find(r => r.id === 'ot')
      counts[region.id] += item.reports || 1
    })

    const maxValue = Math.max(...Object.values(counts), 1)
    return regionMap.map(region => {
      const value = counts[region.id]
      const intensity = Math.round((value / maxValue) * 100)
      return {
        ...region,
        value,
        color: `linear-gradient(90deg, rgba(37,99,235,0.22), rgba(37,99,235,0.22) ${intensity}%, rgba(148,163,184,0.08) ${intensity}%)`
      }
    })
  }

  return (
    <div>
      <section className="card">
        <div className="hero">
          <h2>Enterprise Admin Dashboard</h2>
          <p>Monitor community reports, verify caller reputation, and manage user access from a unified control center.</p>
        </div>

        {loading && <div className="status">Loading admin dashboard...</div>}
        {loadError && <div className="status error">{loadError}</div>}

        {!profile && !loading && !loadError && (
          <div className="status">Log in first on the Login page to access admin controls.</div>
        )}

        {profile && (
          <div className="result">
            <h3>Welcome, {profile.phoneNumber}</h3>
            <div className="row" style={{ gap: '12px', flexWrap: 'wrap' }}>
              <span className="badge success">{profile.status}</span>
              <span className="badge">{profile.deviceId || 'web-demo'}</span>
              <span className="badge">Free tier</span>
            </div>
            <p style={{ marginTop: '12px' }}>Use this page to review high-risk numbers, share community reports, and keep service access in control.</p>
          </div>
        )}
      </section>

      <section className="card">
        <div className="metric-grid">
          <div className="metric-card">
            <h4>Top reported callers</h4>
            <strong>{topSpam.length}</strong>
            <p>Numbers flagged by the community in the current session.</p>
          </div>
          <div className="metric-card">
            <h4>Total reports</h4>
            <strong>{spamOverview?.totalReports ?? 0}</strong>
            <p>All community and operator spam reports currently stored.</p>
          </div>
          <div className="metric-card">
            <h4>High-risk numbers</h4>
            <strong>{spamOverview?.highRiskNumbers ?? 0}</strong>
            <p>Numbers above the enterprise rejection review threshold.</p>
          </div>
          <div className="metric-card">
            <h4>Blocked callers</h4>
            <strong>{blockedNumbers.length}</strong>
            <p>Numbers currently blocked by your policy.</p>
          </div>
          <div className="metric-card">
            <h4>Recent lookups</h4>
            <strong>{lookupHistory.length}</strong>
            <p>Most recent searches from this browser session.</p>
          </div>
          <div className="metric-card">
            <h4>Outgoing calls</h4>
            <strong>{callLogsCount}</strong>
            <p>Calls dialed from the app in this browser session.</p>
          </div>
          <div className="metric-card">
            <h4>Actionable intelligence</h4>
            <strong>{profile ? 'Available' : 'Sign in'}</strong>
            <p>Real-time protection and reporting for business users.</p>
          </div>
        </div>
      </section>

      <section className="card">
        <h3>Top Reported Numbers</h3>
        {topSpam.length === 0 ? (
          <div className="status">No spam summary available yet.</div>
        ) : (
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Phone</th>
                  <th>Spam score</th>
                  <th>Reports</th>
                  <th>Risk</th>
                </tr>
              </thead>
              <tbody>
                {topSpam.map(item => (
                  <tr key={item.phoneNumber}>
                    <td>{item.phoneNumber}</td>
                    <td>{item.spamScore}</td>
                    <td>{item.reports}</td>
                    <td>{item.riskLevel}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="card">
        <h3>Blocked Caller Audit</h3>
        <p className="muted">Review and unblock numbers that are currently blocked under your policy.</p>
        {blockedNumbers.length === 0 ? (
          <div className="status">No blocked numbers are currently active.</div>
        ) : (
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Phone</th>
                  <th>Blocked At</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {blockedNumbers.map(item => (
                  <tr key={item.phoneNumber}>
                    <td>{item.phoneNumber}</td>
                    <td>{item.blockedAt ? new Date(item.blockedAt).toLocaleString() : 'Unknown'}</td>
                    <td>
                      <button type="button" className="secondary" onClick={() => doAuditUnblock(item.phoneNumber)}>
                        Unblock
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="card">
        <h3>Threat Heat Snapshot</h3>
        <p className="muted">A quick visual view of the highest-risk callers based on community reports.</p>
        {topSpam.length === 0 ? (
          <div className="status">No heat snapshot available until callers are reported.</div>
        ) : (
          <div className="chart-panel">
            {topSpam.slice(0, 6).map(item => {
              const maxScore = Math.max(...topSpam.map(v => v.spamScore || 0), 1)
              const width = ((item.spamScore || 0) / maxScore) * 100
              return (
                <div className="chart-row" key={item.phoneNumber}>
                  <span className="chart-label">{item.phoneNumber}</span>
                  <div className="chart-track">
                    <div className="chart-fill" style={{ width: `${width}%` }}>
                      {item.spamScore}
                    </div>
                  </div>
                </div>
              )
            })}
          </div>
        )}
      </section>

      <section className="card">
        <h3>Geographic Heatmap</h3>
        <p className="muted">Regional risk intensity based on recent report volume. Darker regions indicate more flagged activity.</p>
        {topSpam.length === 0 ? (
          <div className="status">No geographic data available until callers are reported.</div>
        ) : (
          <>
            <div className="map-grid">
              {getHeatRegions(topSpam).map(region => (
                <div className="region-card" key={region.id}>
                  <div className="region-name">{region.label}</div>
                  <div className="region-value">{region.value} reports</div>
                  <div className="heat-bar" style={{ background: region.color }} />
                </div>
              ))}
            </div>
            <div className="map-legend">
              <span>Low risk</span>
              <div className="legend-swatch light" />
              <div className="legend-swatch moderate" />
              <div className="legend-swatch intense" />
              <span>High risk</span>
            </div>
          </>
        )}
      </section>

      <section className="card">
        <h3>Recent Lookup History</h3>
        {lookupHistory.length === 0 ? (
          <div className="status">No recent lookups yet.</div>
        ) : (
          <ul style={{ paddingLeft: '18px', margin: 0 }}>
            {lookupHistory.map((item, index) => (
              <li key={`${item.phone}-${index}`} style={{ marginBottom: 12 }}>
                <strong>{item.phone}</strong> — {item.callerName || 'Unknown'} — Score {item.spamScore ?? 0}
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="card">
        <h3>Send a System Report</h3>
        <form onSubmit={doReport}>
          <label>Phone number</label>
          <input value={reportPhone} onChange={e => setReportPhone(e.target.value)} placeholder="+27110000001" />

          <label>Category</label>
          <select value={reportCategory} onChange={e => setReportCategory(e.target.value)}>
            <option value="SPAM">SPAM</option>
            <option value="FRAUD">FRAUD</option>
            <option value="LEGIT">LEGIT</option>
            <option value="ROBOCALL">ROBOCALL</option>
          </select>

          <label>Notes</label>
          <textarea value={reportNotes} onChange={e => setReportNotes(e.target.value)} placeholder="Example: robocall from 08xx" />

          <div className="row">
            <button type="submit">Submit Report</button>
          </div>
        </form>

        {message && <div className={`status ${messageType === 'success' ? 'success' : messageType === 'error' ? 'error' : ''}`}>{message}</div>}
      </section>
    </div>
  )
}
