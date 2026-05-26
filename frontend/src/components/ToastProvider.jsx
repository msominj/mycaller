import React, { createContext, useContext, useState, useCallback } from 'react'
import Toast from './Toast'
import Spinner from './Spinner'

const ToastContext = createContext(null)

export function useToast() {
  const ctx = useContext(ToastContext)
  if (!ctx) throw new Error('useToast must be used within ToastProvider')
  return ctx
}

export function ToastProvider({ children }){
  const [toast, setToast] = useState({ message: '', type: 'success' })
  const [loading, setLoading] = useState(false)

  const showToast = useCallback((message, type='success', ttl=3500) => {
    setToast({ message, type })
    if (ttl && ttl > 0) {
      setTimeout(() => setToast({ message: '', type }), ttl)
    }
  }, [])

  const hideToast = useCallback(() => setToast({ message: '', type: toast.type }), [toast.type])

  const ctx = {
    showToast,
    hideToast,
    setLoading,
    isLoading: loading
  }

  return (
    <ToastContext.Provider value={ctx}>
      {children}
      {toast.message && <Toast message={toast.message} type={toast.type} onClose={hideToast} />}
      {loading && (
        <div style={{ position: 'fixed', inset: 0, display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1100, pointerEvents: 'none' }}>
          <div style={{background: 'rgba(0,0,0,0.35)', padding: 18, borderRadius: 12, pointerEvents: 'auto'}}>
            <Spinner size={36} />
          </div>
        </div>
      )}
    </ToastContext.Provider>
  )
}

export default ToastProvider
