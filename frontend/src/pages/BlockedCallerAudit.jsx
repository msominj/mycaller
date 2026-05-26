import React, { useEffect, useState } from 'react';
import { getBlockAudit, unblockNumber } from '../api';
import { useAuth } from '../components/AuthProvider';
import { useToast } from '../components/ToastProvider';

export default function BlockedCallerAudit() {
  const [audit, setAudit] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [reason, setReason] = useState('');
  const { user } = useAuth();
  const toast = useToast();

  useEffect(() => {
    fetchAudit();
    // eslint-disable-next-line
  }, []);

  async function fetchAudit() {
    setLoading(true);
    try {
      const data = await getBlockAudit();
      setAudit(data);
    } catch (e) {
      toast.error('Failed to load audit history');
    }
    setLoading(false);
  }

  async function handleUnblock(number) {
    try {
      await unblockNumber(number, reason);
      toast.success('Number unblocked');
      setReason('');
      fetchAudit();
    } catch (e) {
      toast.error('Failed to unblock');
    }
  }

  function handleExportCSV() {
    const rows = filteredAudit.map(e => [e.phoneNumber, e.blocked ? 'Block' : 'Unblock', e.userId, e.eventAt ? new Date(e.eventAt).toLocaleString() : '', e.reason || '']);
    let csv = 'Number,Action,User,Date,Reason\n';
    csv += rows.map(r => r.map(x => `"${String(x).replace(/"/g, '""')}` ).join(',')).join('\n');
    const blob = new Blob([csv], { type: 'text/csv' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'blocked_caller_audit.csv';
    a.click();
    URL.revokeObjectURL(url);
  }

  // Filtering and pagination
  const filteredAudit = audit.filter(e =>
    (!search || e.phoneNumber.includes(search) || (e.userId && e.userId.includes(search)))
  );
  const totalPages = Math.ceil(filteredAudit.length / pageSize);
  const pagedAudit = filteredAudit.slice((page - 1) * pageSize, page * pageSize);

  return (
    <div className="audit-page">
      <h2>Blocked Caller Audit</h2>
      <div style={{ marginBottom: 16 }}>
        <input
          type="text"
          placeholder="Search by number or user..."
          value={search}
          onChange={e => setSearch(e.target.value)}
          style={{ marginRight: 8 }}
        />
        <button onClick={handleExportCSV}>Export CSV</button>
      </div>
      <div style={{ marginBottom: 16 }}>
        <label>
          Reason for unblock:
          <input
            type="text"
            value={reason}
            onChange={e => setReason(e.target.value)}
            style={{ marginLeft: 8 }}
          />
        </label>
      </div>
      <div style={{ marginBottom: 16 }}>
        <b>Total events:</b> {filteredAudit.length} | <b>Page:</b> {page} / {totalPages || 1}
      </div>
      {loading ? (
        <div>Loading...</div>
      ) : (
        <table className="audit-table">
          <thead>
            <tr>
              <th>Number</th>
              <th>Action</th>
              <th>User</th>
              <th>Date</th>
              <th>Reason</th>
              <th>Highlight</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {pagedAudit.length === 0 ? (
              <tr><td colSpan={7}>No audit events</td></tr>
            ) : (
              pagedAudit.map((e, idx) => {
                const isRecent = e.eventAt && (Date.now() - new Date(e.eventAt).getTime() < 1000 * 60 * 60 * 24);
                return (
                  <tr key={e.phoneNumber + e.eventAt} style={isRecent ? { background: '#e0ffe0' } : {}}>
                    <td>{e.phoneNumber}</td>
                    <td>{e.blocked ? 'Block' : 'Unblock'}</td>
                    <td>{e.userId}</td>
                    <td>{e.eventAt ? new Date(e.eventAt).toLocaleString() : '-'}</td>
                    <td>{e.reason || '-'}</td>
                    <td>{isRecent ? 'Recent' : ''}</td>
                    <td>
                      {!e.blocked && user?.isAdmin && (
                        <button onClick={() => handleUnblock(e.phoneNumber)} disabled={loading}>Unblock</button>
                      )}
                    </td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      )}
      <div style={{ marginTop: 16 }}>
        <button onClick={() => setPage(p => Math.max(1, p - 1))} disabled={page === 1}>Prev</button>
        <button onClick={() => setPage(p => Math.min(totalPages, p + 1))} disabled={page === totalPages}>Next</button>
        <span style={{ marginLeft: 8 }}>
          Page size:
          <select value={pageSize} onChange={e => setPageSize(Number(e.target.value))}>
            {[5, 10, 20, 50].map(sz => <option key={sz} value={sz}>{sz}</option>)}
          </select>
        </span>
      </div>
    </div>
  );
}
