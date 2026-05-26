import React, { useEffect, useMemo, useState } from 'react'
import { getProfile, updateProfile } from '../api'
import { useToast } from '../components/ToastProvider'
import Spinner from '../components/Spinner'

export default function Profile() {
  const { showToast } = useToast()
  const [profile, setProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [edit, setEdit] = useState(false)
  const [avatarFailed, setAvatarFailed] = useState(false)
  const [form, setForm] = useState({ name: '', email: '', avatar: '' })

  useEffect(() => {
    fetchProfile()
  }, [])

  const displayName = profile?.name || 'Mycaller User'
  const initials = useMemo(() => {
    const source = (edit ? form.name : displayName) || profile?.phoneNumber || 'MU'
    return source
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map(part => part[0]?.toUpperCase())
      .join('') || 'MU'
  }, [displayName, edit, form.name, profile?.phoneNumber])

  const previewAvatar = edit ? form.avatar : profile?.avatar
  const showAvatarImage = previewAvatar && !avatarFailed

  async function fetchProfile() {
    setLoading(true)
    try {
      const data = await getProfile()
      setProfile(data)
      setForm({ name: data.name || '', email: data.email || '', avatar: data.avatar || '' })
      setAvatarFailed(false)
    } catch (e) {
      showToast('Failed to load profile. Please sign in again.', 'error')
    }
    setLoading(false)
  }

  async function handleSave(e) {
    e.preventDefault()
    setSaving(true)
    try {
      const updated = await updateProfile({
        name: form.name.trim(),
        email: form.email.trim(),
        avatar: form.avatar.trim()
      })
      setProfile(updated)
      setForm({ name: updated.name || '', email: updated.email || '', avatar: updated.avatar || '' })
      setEdit(false)
      setAvatarFailed(false)
      showToast('Profile updated.', 'success')
    } catch (e) {
      showToast('Failed to update profile. Check the email and avatar URL.', 'error')
    } finally {
      setSaving(false)
    }
  }

  function handleChange(e) {
    if (e.target.name === 'avatar') setAvatarFailed(false)
    setForm(f => ({ ...f, [e.target.name]: e.target.value }))
  }

  function cancelEdit() {
    setForm({ name: profile.name || '', email: profile.email || '', avatar: profile.avatar || '' })
    setAvatarFailed(false)
    setEdit(false)
  }

  if (loading) {
    return (
      <section className="card">
        <div className="status"><Spinner size={18} /> Loading profile...</div>
      </section>
    )
  }

  if (!profile) {
    return (
      <section className="card">
        <div className="status error">No profile found. Please log in to manage your account.</div>
      </section>
    )
  }

  return (
    <div className="profile-page">
      <section className="profile-shell">
        <div className="profile-cover" />
        <div className="profile-header">
          <div className="avatar-frame">
            {showAvatarImage ? (
              <img src={previewAvatar} alt={`${displayName} avatar`} onError={() => setAvatarFailed(true)} />
            ) : (
              <span>{initials}</span>
            )}
          </div>
          <div className="profile-title">
            <h2>{displayName}</h2>
            <p>{profile.email || 'Add an email address to complete this profile.'}</p>
            <div className="profile-badges">
              <span className={`badge ${profile.status === 'ACTIVE' ? 'success' : 'warning'}`}>{profile.status}</span>
              <span className="badge">{profile.phoneNumber}</span>
            </div>
          </div>
          <div className="profile-actions">
            {!edit && <button type="button" onClick={() => setEdit(true)}>Edit Profile</button>}
          </div>
        </div>

        <div className="profile-content">
          <section className="profile-panel">
            <h3>Profile Details</h3>
            {edit ? (
              <form onSubmit={handleSave} className="settings-form">
                <label>Display name</label>
                <input name="name" value={form.name} onChange={handleChange} placeholder="Jane Mokoena" />

                <label>Email address</label>
                <input name="email" type="email" value={form.email} onChange={handleChange} placeholder="jane@company.com" />

                <label>Avatar URL</label>
                <div className="avatar-input-row">
                  <input name="avatar" value={form.avatar} onChange={handleChange} placeholder="https://example.com/avatar.jpg" />
                  <button type="button" className="secondary" onClick={() => setForm(f => ({ ...f, avatar: '' }))}>Remove</button>
                </div>

                <div className="row">
                  <button type="submit" disabled={saving}>{saving ? 'Saving...' : 'Save Changes'}</button>
                  <button type="button" className="secondary" onClick={cancelEdit} disabled={saving}>Cancel</button>
                </div>
              </form>
            ) : (
              <div className="profile-fields">
                <div>
                  <span>Display name</span>
                  <strong>{profile.name || 'Not set'}</strong>
                </div>
                <div>
                  <span>Email</span>
                  <strong>{profile.email || 'Not set'}</strong>
                </div>
                <div>
                  <span>Device</span>
                  <strong>{profile.deviceId || 'No device linked'}</strong>
                </div>
              </div>
            )}
          </section>

          <aside className="profile-panel profile-side">
            <h3>Account</h3>
            <div className="account-list">
              <div>
                <span>User ID</span>
                <code>{profile.userId}</code>
              </div>
              <div>
                <span>Phone number</span>
                <strong>{profile.phoneNumber}</strong>
              </div>
              <div>
                <span>Subscription</span>
                <strong>{profile.status}</strong>
              </div>
            </div>
          </aside>
        </div>
      </section>
    </div>
  )
}
