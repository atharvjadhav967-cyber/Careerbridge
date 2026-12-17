import { useEffect, useState } from 'react';
import api, { errMsg } from '../api';
import { Msg, Badge, fmt, skillsToArray } from '../ui.jsx';

export default function Company() {
  const [tab, setTab] = useState('jobs');
  return (
    <>
      <div className="tabs">
        {[['jobs', 'Jobs'], ['applicants', 'Applicants'], ['profile', 'Company profile']].map(([k, l]) => (
          <button key={k} className={tab === k ? 'active' : ''} onClick={() => setTab(k)}>{l}</button>
        ))}
      </div>
      {tab === 'jobs' && <Jobs />}
      {tab === 'applicants' && <Applicants />}
      {tab === 'profile' && <Profile />}
    </>
  );
}

const emptyJob = { title: '', description: '', location: '', type: 'INTERNSHIP', stipend: '', skills: '', deadline: '' };

function Jobs() {
  const [jobs, setJobs] = useState([]);
  const [f, setF] = useState(emptyJob);
  const [msg, setMsg] = useState(null);
  const load = () => api.get('/api/company/jobs').then((r) => setJobs(r.data)).catch((e) => setMsg({ type: 'error', text: errMsg(e) }));
  useEffect(() => { load(); }, []);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const post = async (e) => {
    e.preventDefault();
    try {
      await api.post('/api/company/jobs', { ...f, requiredSkills: skillsToArray(f.skills), deadline: f.deadline || null });
      setF(emptyJob);
      setMsg({ type: 'ok', text: 'Job posted' });
      load();
    } catch (e2) { setMsg({ type: 'error', text: errMsg(e2) }); }
  };
  const close = async (id) => { try { await api.patch(`/api/company/jobs/${id}/close`); load(); } catch (e) { setMsg({ type: 'error', text: errMsg(e) }); } };

  return (
    <div className="grid two">
      <form className="card" onSubmit={post}>
        <h3>Post a job</h3>
        <Msg m={msg} />
        <label>Title<input required value={f.title} onChange={set('title')} /></label>
        <label>Description<textarea required rows={4} value={f.description} onChange={set('description')} /></label>
        <label>Location<input value={f.location} onChange={set('location')} /></label>
        <label>Type
          <select value={f.type} onChange={set('type')}><option value="INTERNSHIP">Internship</option><option value="FULL_TIME">Full time</option></select>
        </label>
        <label>Stipend / salary<input value={f.stipend} onChange={set('stipend')} /></label>
        <label>Required skills (comma separated)<input value={f.skills} onChange={set('skills')} /></label>
        <label>Apply by<input type="date" value={f.deadline} onChange={set('deadline')} /></label>
        <button>Post job</button>
      </form>
      <div>
        <h3>Your jobs</h3>
        {jobs.length === 0 && <p className="muted">You haven't posted any jobs yet.</p>}
        {jobs.map((j) => (
          <div className="card" key={j.id}>
            <strong>{j.title}</strong> <span className={`badge ${j.active ? 'SHORTLISTED' : 'REJECTED'}`}>{j.active ? 'open' : 'closed'}</span>
            <p className="muted">{j.type} · {j.location || 'Remote'} {j.deadline && `· by ${j.deadline}`}</p>
            {j.active && <button className="ghost" onClick={() => close(j.id)}>Close job</button>}
          </div>
        ))}
      </div>
    </div>
  );
}

function Applicants() {
  const [jobs, setJobs] = useState([]);
  const [jobId, setJobId] = useState('');
  const [apps, setApps] = useState([]);
  const [msg, setMsg] = useState(null);
  const [sched, setSched] = useState(null); // { id, at, mode, link }

  useEffect(() => { api.get('/api/company/jobs').then((r) => setJobs(r.data)); }, []);
  const load = async (id) => {
    setJobId(id);
    if (!id) return setApps([]);
    try { const { data } = await api.get(`/api/company/jobs/${id}/applications`); setApps(data); }
    catch (e) { setMsg({ type: 'error', text: errMsg(e) }); }
  };

  const setStatus = async (id, status) => {
    try { await api.patch(`/api/company/applications/${id}/status`, { status }); load(jobId); }
    catch (e) { setMsg({ type: 'error', text: errMsg(e) }); }
  };
  const resume = async (id) => {
    try { const { data } = await api.get(`/api/company/applications/${id}/resume-url`); window.open(data.url, '_blank'); }
    catch (e) { setMsg({ type: 'error', text: errMsg(e) }); }
  };
  const schedule = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/api/company/applications/${sched.id}/interview`, { interviewAt: sched.at, mode: sched.mode, link: sched.link });
      setSched(null);
      setMsg({ type: 'ok', text: 'Interview scheduled' });
      load(jobId);
    } catch (e2) { setMsg({ type: 'error', text: errMsg(e2) }); }
  };

  return (
    <>
      <label>Select a job
        <select value={jobId} onChange={(e) => load(e.target.value)}>
          <option value="">— choose —</option>
          {jobs.map((j) => <option key={j.id} value={j.id}>{j.title}</option>)}
        </select>
      </label>
      <Msg m={msg} />
      {jobId && apps.length === 0 && <p className="muted">No applications for this job yet.</p>}
      <div className="table-wrap">
        {apps.length > 0 && (
          <table>
            <thead><tr><th>Candidate</th><th>College / CGPA</th><th>Skills</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
              {apps.map((a) => (
                <tr key={a.id}>
                  <td>{a.studentName}<br /><small className="muted">{a.studentEmail}</small></td>
                  <td>{a.college || '—'} / {a.cgpa ?? '—'}</td>
                  <td>{a.skills.map((s) => <span className="chip" key={s}>{s}</span>)}</td>
                  <td><Badge status={a.status} />{a.interviewAt && <><br /><small>{fmt(a.interviewAt)}</small></>}</td>
                  <td className="actions">
                    {a.hasResume && <button className="ghost" onClick={() => resume(a.id)}>Resume</button>}
                    <button onClick={() => setStatus(a.id, 'SHORTLISTED')} disabled={a.status !== 'APPLIED'}>Shortlist</button>
                    <button className="danger" onClick={() => setStatus(a.id, 'REJECTED')} disabled={a.status === 'REJECTED'}>Reject</button>
                    {(a.status === 'SHORTLISTED' || a.status === 'INTERVIEW_SCHEDULED') &&
                      <button className="ghost" onClick={() => setSched({ id: a.id, at: '', mode: 'ONLINE', link: '' })}>Schedule interview</button>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
      {sched && (
        <form className="card narrow" onSubmit={schedule}>
          <h3>Schedule interview</h3>
          <label>Date & time<input type="datetime-local" required value={sched.at} onChange={(e) => setSched({ ...sched, at: e.target.value })} /></label>
          <label>Mode
            <select value={sched.mode} onChange={(e) => setSched({ ...sched, mode: e.target.value })}><option>ONLINE</option><option>OFFLINE</option></select>
          </label>
          <label>Meeting link or address<input value={sched.link} onChange={(e) => setSched({ ...sched, link: e.target.value })} /></label>
          <div className="row"><button>Confirm</button><button type="button" className="ghost" onClick={() => setSched(null)}>Cancel</button></div>
        </form>
      )}
    </>
  );
}

function Profile() {
  const [p, setP] = useState(null);
  const [msg, setMsg] = useState(null);
  useEffect(() => { api.get('/api/company/profile').then((r) => setP(r.data)).catch((e) => setMsg({ type: 'error', text: errMsg(e) })); }, []);
  if (!p) return <Msg m={msg} />;
  const set = (k) => (e) => setP({ ...p, [k]: e.target.value });
  const save = async (e) => {
    e.preventDefault();
    try { await api.put('/api/company/profile', p); setMsg({ type: 'ok', text: 'Profile saved' }); }
    catch (e2) { setMsg({ type: 'error', text: errMsg(e2) }); }
  };
  return (
    <form className="card narrow" onSubmit={save}>
      <h3>Company profile</h3>
      <Msg m={msg} />
      <label>Company name<input required value={p.name || ''} onChange={set('name')} /></label>
      <label>Website<input value={p.website || ''} onChange={set('website')} /></label>
      <label>Location<input value={p.location || ''} onChange={set('location')} /></label>
      <label>About<textarea rows={4} value={p.description || ''} onChange={set('description')} /></label>
      <button>Save profile</button>
    </form>
  );
}
