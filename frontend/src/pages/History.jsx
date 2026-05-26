import React, { useEffect, useState } from 'react'

export default function History() {
  const [history, setHistory] = useState([])

  useEffect(() => {
    const h = JSON.parse(localStorage.getItem('lookupHistory') || '[]')
    setHistory(h.reverse())
  }, [])

  return (
    <div>
      <section className="card">
        <div className="hero">
          <h2>Lookup History</h2>
          <p>Review your most recent caller identity checks and trust score lookups in one place.</p>
        </div>

        {history.length === 0 ? (
          <div className="status">No recent lookups</div>
        ) : (
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Phone</th>
                  <th>Caller</th>
                  <th>Trust score</th>
                </tr>
              </thead>
              <tbody>
                {history.map((item, idx) => (
                  <tr key={idx}>
                    <td>{item.phone}</td>
                    <td>{item.callerName || 'Unknown'}</td>
                    <td>{item.spamScore ?? 0}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}
