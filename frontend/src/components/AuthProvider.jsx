import React, { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { getProfile, logoutSession } from '../api'

const AuthContext = createContext(null)
const COOKIE_NAME = 'mycaller_token'

function readCookie(name) {
  if (typeof document === 'undefined') return null
  const value = `; ${document.cookie}`
  const parts = value.split(`; ${name}=`)
  if (parts.length === 2) {
    return decodeURIComponent(parts.pop().split(';').shift())
  }
  return null
}

function setCookie(name, value, maxAgeSeconds = 86400) {
  if (typeof document === 'undefined') return
  document.cookie = `${name}=${encodeURIComponent(value)}; path=/; max-age=${maxAgeSeconds}; SameSite=Lax`
}

function deleteCookie(name) {
  if (typeof document === 'undefined') return
  document.cookie = `${name}=; path=/; max-age=0; SameSite=Lax`
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}

export function AuthProvider({ children }) {
  const [profile, setProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [token, setToken] = useState(() => readCookie(COOKIE_NAME))

  useEffect(() => {
    const currentToken = readCookie(COOKIE_NAME)
    if (!currentToken) {
      setLoading(false)
      return
    }

    setToken(currentToken)
    getProfile()
      .then(setProfile)
      .catch(() => {
        setProfile(null)
        deleteCookie(COOKIE_NAME)
        setToken(null)
      })
      .finally(() => setLoading(false))
  }, [])

  const login = async (newToken) => {
    if (newToken) {
      setCookie(COOKIE_NAME, newToken)
      setToken(newToken)
    }
    const userProfile = await getProfile()
    setProfile(userProfile)
    return userProfile
  }

  const logout = async () => {
    try {
      await logoutSession()
    } catch (err) {
      // Local cleanup still gives the user a logged-out browser state.
    }
    deleteCookie(COOKIE_NAME)
    setToken(null)
    setProfile(null)
  }

  const value = useMemo(
    () => ({ profile, loading, isAuthenticated: Boolean(token), login, logout }),
    [profile, loading, token]
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export default AuthProvider
