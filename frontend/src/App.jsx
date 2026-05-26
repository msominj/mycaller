import React, { useState } from 'react'
import { BrowserRouter, Routes, Route, NavLink } from 'react-router-dom'
import BlockedCallerAudit from './pages/BlockedCallerAudit';
import Profile from './pages/Profile';
import Lookup from './pages/Lookup'
import Login from './pages/Login'
import Register from './pages/Register';
import Consent from './pages/Consent'
import Subscription from './pages/Subscription'
import History from './pages/History'
import Blocklist from './pages/Blocklist'
import CallLogs from './pages/CallLogs'
import Admin from './pages/Admin'
import { useAuth } from './components/AuthProvider'

function MenuAvatar({ avatar, initials }) {
  const [failed, setFailed] = useState(false)
  return (
    <span className="nav-avatar">
      {avatar && !failed ? <img src={avatar} alt="" onError={() => setFailed(true)} /> : <span>{initials}</span>}
    </span>
  )
}

export default function App() {
  const { profile, isAuthenticated, logout } = useAuth()
  const displayName = profile?.name || profile?.email || profile?.phoneNumber || 'Account'
  const initials = displayName
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map(part => part[0]?.toUpperCase())
    .join('') || 'MC'

  return (
    <BrowserRouter>
      <div className="app">
        <header className="app-header">
          <div className="brand-lockup">
            <NavLink to="/" className="brand-mark" aria-label="Mycaller home">M</NavLink>
            <div>
              <div className="brand">Mycaller</div>
              <p className="tagline">Caller intelligence and risk control</p>
            </div>
          </div>

          <nav className="main-nav" aria-label="Primary navigation">
            <NavLink to="/" end className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>Lookup</NavLink>
            <NavLink to="/calls" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>Calls</NavLink>
            <NavLink to="/blocklist" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>Blocklist</NavLink>
            <NavLink to="/history" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>History</NavLink>
            <NavLink to="/admin" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>Admin</NavLink>
            <NavLink to="/audit" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>Audit</NavLink>
            <NavLink to="/consent" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>Consent</NavLink>
            <NavLink to="/subscription" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>Plan</NavLink>
          </nav>

          <div className="account-nav">
            {isAuthenticated ? (
              <>
                <NavLink to="/profile" className="account-chip" title="Open profile">
                  <MenuAvatar avatar={profile?.avatar} initials={initials} />
                  <span className="account-copy">
                    <strong>{displayName}</strong>
                    <small>{profile?.authProvider || 'SIGNED IN'}</small>
                  </span>
                </NavLink>
                <button type="button" className="icon-text-button" onClick={logout}>Logout</button>
              </>
            ) : (
              <NavLink to="/login" className={({ isActive }) => isActive ? 'sign-in-button active' : 'sign-in-button'}>Sign in</NavLink>
            )}
          </div>
        </header>

        <main>
          <Routes>
            <Route path="/" element={<Lookup />} />
            <Route path="/login" element={<Login />} />
            <Route path="/profile" element={<Profile />} />
            <Route path="/admin" element={<Admin />} />
            <Route path="/register" element={<Register />} />
            <Route path="/consent" element={<Consent />} />
            <Route path="/subscription" element={<Subscription />} />
            <Route path="/history" element={<History />} />
            <Route path="/calls" element={<CallLogs />} />
            <Route path="/blocklist" element={<Blocklist />} />
            <Route path="/audit" element={<BlockedCallerAudit />} />
          </Routes>
        </main>

        <footer>
          <small>Mycaller enterprise demo · backend API proxy to <code>/api</code></small>
        </footer>
      </div>
    </BrowserRouter>
  )
}
