import React, { useState, useEffect } from 'react'
import { useToast } from '../components/ToastProvider'
import { getBlockedNumbers, blockNumber, blockNumbersBulk, unblockNumber } from '../api'

export default function Blocklist() {
  const [blocks, setBlocks] = useState([])
  const [phone, setPhone] = useState('')
  const [bulkPhones, setBulkPhones] = useState('')
  const [loading, setLoading] = useState(false)
  const { showToast } = useToast()

  useEffect(() => {
    setLoading(true)
    getBlockedNumbers()
      .then(items => setBlocks(items.map(i => i.phoneNumber)))
      .catch(() => showToast('Unable to load blocklist. Please refresh.', 'error'))
      .finally(() => setLoading(false))
  }, [showToast])

  async function addBlock(e) {
    e?.preventDefault()
    if (!phone) return
    setLoading(true)
    try {
      await blockNumber({ phoneNumber: phone })
      setBlocks(prev => [...new Set([...prev, phone])])
      showToast('Number blocked successfully.', 'success')
      setPhone('')
    } catch (err) {
      showToast('Unable to block this number. Please try again.', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function addBulkBlocks(e) {
    e?.preventDefault()
    const phoneNumbers = bulkPhones.split(/\r?\n|,/).map(item => item.trim()).filter(Boolean)
    if (phoneNumbers.length === 0) return
    setLoading(true)
    try {
      const response = await blockNumbersBulk({ phoneNumbers, reason: 'Bulk enterprise blocklist import' })
      setBlocks(prev => [...new Set([...prev, ...response.numbers.map(item => item.phoneNumber)])])
      showToast(`${response.blocked} numbers blocked successfully.`, 'success')
      setBulkPhones('')
    } catch (err) {
      showToast('Unable to import blocklist. Please check the numbers and try again.', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function removeBlock(p) {
    setLoading(true)
    try {
      await unblockNumber(p)
      setBlocks(prev => prev.filter(x => x !== p))
      showToast('Number removed from blocklist.', 'success')
    } catch (err) {
      showToast('Unable to unblock this number. Please try again.', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <section className="card">
        <div className="hero">
          <h2>Call Blocklist</h2>
          <p>Manage your persistent blocklist. Numbers you block here are enforced across lookups and call policy.</p>
        </div>

        <form onSubmit={addBlock}>
          <label>Phone number to block</label>
          <input value={phone} onChange={e => setPhone(e.target.value)} placeholder="+27110000001" disabled={loading} />
          <div className="row">
            <button type="submit" disabled={loading || !phone}>Add Block</button>
          </div>
        </form>

        <form onSubmit={addBulkBlocks}>
          <label>Bulk block import</label>
          <textarea value={bulkPhones} onChange={e => setBulkPhones(e.target.value)} placeholder="+27110000001, +27112223333" disabled={loading} />
          <div className="row">
            <button type="submit" className="secondary" disabled={loading || !bulkPhones}>Import Blocks</button>
          </div>
        </form>

        {loading && <div className="status">Loading blocklist...</div>}

        {!loading && blocks.length === 0 ? (
          <div className="status">Your blocklist is empty.</div>
        ) : (
          <div className="result">
            <ul style={{ margin: 0, paddingLeft: '18px' }}>
              {blocks.map(p => (
                <li key={p} style={{ marginBottom: 12, display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                  <span>{p}</span>
                  <button type="button" className="danger" onClick={() => removeBlock(p)} disabled={loading}>Unblock</button>
                </li>
              ))}
            </ul>
          </div>
        )}
      </section>
    </div>
  )
}
