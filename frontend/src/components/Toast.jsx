import React, { useEffect } from 'react'

export default function Toast({ message, type = 'success', onClose, ttl = 3500 }) {
  useEffect(() => {
    if (!message) return
    const id = setTimeout(() => onClose && onClose(), ttl)
    return () => clearTimeout(id)
  }, [message, ttl, onClose])

  if (!message) return null

  return (
    <div className={`toast ${type}`} role="status" aria-live="polite">
      <div className="toast-message">{message}</div>
      <button className="toast-close" onClick={() => onClose && onClose()}>×</button>
    </div>
  )
}
