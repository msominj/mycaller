import React from 'react'
import { createRoot } from 'react-dom/client'
import App from './App'
import './styles.css'
import AuthProvider from './components/AuthProvider'
import ToastProvider from './components/ToastProvider'

createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <AuthProvider>
      <ToastProvider>
        <App />
      </ToastProvider>
    </AuthProvider>
  </React.StrictMode>
)
