import { useEffect, useState } from 'react';
import api, { errMsg } from '../api';
import { Msg, Badge, fmt } from '../ui.jsx';

export default function Admin() {
  const [tab, setTab] = useState('dash');
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);
  const [jobs, setJobs] = useState([]);
  const [apps, setApps] = useState([]);
  const [msg, setMsg] = useState(null);

  const load = async () => {
    try {
      const [s, u, j, a] = await Promise.all([api.get('/api/admin/stats'), api.get('/api/admin/users'), api.get('/api/admin/jobs'), api.get('/api/admin/applications')]);
      setStats(s.data); setUsers(u.data); setJobs(j.data); setApps(a.data);
    } catch (e) { setMsg({ type: 'error', text: errMsg(e) }); }
  };
  useEffect(() => { load(); }, []);

  const toggle = async (u) => { try { await api.patch(`/api/admin/users/${u.id}/enabled`, null, { params: { value: !u.enabled } }); load(); } catch (e) { setMsg({ type: 'error', text: errMsg(e) }); } };
  const del = async (id) => { if (!confirm('Delete this job and all its applications?')) return; try { await api.delete(`/api/admin/jobs/${id}`); load(); } catch (e) { setMsg({ type: 'error', text: errMsg(e) }); } };

  const max = stats ? Math.max(1, ...Object.values(stats.applicationsByStatus)) : 1;

  return (
    <>
      <div className="tabs">
        {[['dash', 'Dashboard'], ['users', 'Users'], ['jobs', 'Jobs'], ['apps', 'Applications']].map(([k, l]) => (
          <button key={k} className={tab === k ? 'active' : ''} onClick={() => setTab(k)}>{l}</button>
        ))}
      </div>
      <Msg m={msg} />
      {tab === 'dash' && stats && (
        <>
          <div className="stats">
            {[['Students', stats.students], ['Companies', stats.companies], ['Jobs', stats.jobs], ['Applications', stats.applications]].map(([l, v]) => (
              <div className="card stat" key={l}><b>{v}</b><span>{l}</span></div>
            ))}
          </div>
          <div className="card">
            <h3>Applications by status</h3>
            {Object.entries(stats.applicationsByStatus).map(([k, v]) => (
              <div className="bar-row" key={k}>
                <span>{k.replace('_', ' ').toLowerCase()}</span>
                <div className="bar"><div style={{ width: `${(v / max) * 100}%` }} /></div>
                <span>{v}</span>
              </div>
            ))}
          </div>
        </>
      )}
      {tab === 'users' && (
        <div className="table-wrap"><table>
          <thead><tr><th>Email</th><th>Role</th><th>Joined</th><th>Status</th><th></th></tr></thead>
          <tbody>{users.map((u) => (
            <tr key={u.id}><td>{u.email}</td><td>{u.role.toLowerCase()}</td><td>{fmt(u.createdAt)}</td><td>{u.enabled ? 'active' : 'disabled'}</td>
              <td>{u.role !== 'ADMIN' && <button className={u.enabled ? 'danger' : ''} onClick={() => toggle(u)}>{u.enabled ? 'Disable' : 'Enable'}</button>}</td></tr>
          ))}</tbody></table></div>
      )}
      {tab === 'jobs' && (
        <div className="table-wrap"><table>
          <thead><tr><th>Title</th><th>Company</th><th>Type</th><th>Open</th><th></th></tr></thead>
          <tbody>{jobs.map((j) => (
            <tr key={j.id}><td>{j.title}</td><td>{j.companyName}</td><td>{j.type}</td><td>{j.active ? 'yes' : 'no'}</td>
              <td><button className="danger" onClick={() => del(j.id)}>Delete</button></td></tr>
          ))}</tbody></table></div>
      )}
      {tab === 'apps' && (
        <div className="table-wrap"><table>
          <thead><tr><th>Student</th><th>Job</th><th>Company</th><th>Applied</th><th>Status</th></tr></thead>
          <tbody>{apps.map((a) => (
            <tr key={a.id}><td>{a.studentName}</td><td>{a.jobTitle}</td><td>{a.companyName}</td><td>{fmt(a.appliedAt)}</td><td><Badge status={a.status} /></td></tr>
          ))}</tbody></table></div>
      )}
    </>
  );
}
