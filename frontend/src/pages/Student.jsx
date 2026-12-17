import { useEffect, useState } from 'react';
import api, { errMsg } from '../api';
import { Msg, Badge, fmt, skillsToArray } from '../ui.jsx';

export default function Student() {
  const [tab, setTab] = useState('jobs');
  return (
    <>
      <div className="tabs">
        {[['jobs', 'Find jobs'], ['apps', 'My applications'], ['profile', 'Profile & resume']].map(([k, l]) => (
          <button key={k} className={tab === k ? 'active' : ''} onClick={() => setTab(k)}>{l}</button>
        ))}
      </div>
      {tab === 'jobs' && <Jobs />}
      {tab === 'apps' && <Applications />}
      {tab === 'profile' && <Profile />}
    </>
  );
}

function Jobs() {
  const [jobs, setJobs] = useState([]);
  const [applied, setApplied] = useState(new Set());
  const [q, setQ] = useState('');
  const [msg, setMsg] = useState(null);

  const load = async (query = '') => {
    try {
      const [j, a] = await Promise.all([api.get('/api/jobs', { params: { q: query } }), api.get('/api/student/applications')]);
      setJobs(j.data);
      setApplied(new Set(a.data.map((x) => x.jobId)));
    } catch (e) { setMsg({ type: 'error', text: errMsg(e) }); }
  };
  useEffect(() => { load(); }, []);

  const apply = async (id) => {
    try {
      await api.post(`/api/student/jobs/${id}/apply`);
      setApplied(new Set([...applied, id]));
      setMsg({ type: 'ok', text: 'Application submitted' });
    } catch (e) { setMsg({ type: 'error', text: errMsg(e) }); }
  };

  return (
    <>
      <form className="row" onSubmit={(e) => { e.preventDefault(); load(q); }}>
        <input placeholder="Search by role, company or location" value={q} onChange={(e) => setQ(e.target.value)} />
        <button>Search</button>
      </form>
      <Msg m={msg} />
      {jobs.length === 0 && <p className="muted">No open jobs match your search.</p>}
      <div className="grid">
        {jobs.map((j) => (
          <article key={j.id} className="card">
            <h3>{j.title}</h3>
            <p className="muted">{j.companyName} · {j.location || 'Remote'} · {j.type}</p>
            <p>{j.description}</p>
            <p>{j.requiredSkills.map((s) => <span className="chip" key={s}>{s}</span>)}</p>
            <p className="muted">{j.stipend && `Pay: ${j.stipend}`} {j.deadline && ` · Apply by ${j.deadline}`}</p>
            <button disabled={applied.has(j.id)} onClick={() => apply(j.id)}>{applied.has(j.id) ? 'Applied' : 'Apply'}</button>
          </article>
        ))}
      </div>
    </>
  );
}

function Applications() {
  const [apps, setApps] = useState([]);
  const [msg, setMsg] = useState(null);
  useEffect(() => {
    api.get('/api/student/applications').then((r) => setApps(r.data)).catch((e) => setMsg({ type: 'error', text: errMsg(e) }));
  }, []);
  return (
    <>
      <Msg m={msg} />
      {apps.length === 0 && <p className="muted">You haven't applied to any jobs yet.</p>}
      <div className="table-wrap">
        {apps.length > 0 && (
          <table>
            <thead><tr><th>Job</th><th>Company</th><th>Applied</th><th>Status</th><th>Interview</th></tr></thead>
            <tbody>
              {apps.map((a) => (
                <tr key={a.id}>
                  <td>{a.jobTitle}</td><td>{a.companyName}</td><td>{fmt(a.appliedAt)}</td>
                  <td><Badge status={a.status} /></td>
                  <td>{a.interviewAt ? <>{fmt(a.interviewAt)} ({a.interviewMode}){a.interviewLink && <> · <a href={a.interviewLink} target="_blank" rel="noreferrer">link</a></>}</> : '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  );
}

function Profile() {
  const [p, setP] = useState(null);
  const [skills, setSkills] = useState('');
  const [msg, setMsg] = useState(null);

  const load = async () => {
    try {
      const { data } = await api.get('/api/student/profile');
      setP(data);
      setSkills(data.skills.join(', '));
    } catch (e) { setMsg({ type: 'error', text: errMsg(e) }); }
  };
  useEffect(() => { load(); }, []);
  if (!p) return <Msg m={msg} />;
  const set = (k) => (e) => setP({ ...p, [k]: e.target.value });

  const save = async (e) => {
    e.preventDefault();
    try {
      const body = { ...p, skills: skillsToArray(skills), graduationYear: p.graduationYear ? Number(p.graduationYear) : null, cgpa: p.cgpa ? Number(p.cgpa) : null };
      await api.put('/api/student/profile', body);
      setMsg({ type: 'ok', text: 'Profile saved' });
    } catch (e2) { setMsg({ type: 'error', text: errMsg(e2) }); }
  };

  const upload = async (e) => {
    const file = e.target.files[0];
    if (!file) return;
    if (file.type !== 'application/pdf') return setMsg({ type: 'error', text: 'Only PDF files are allowed' });
    if (file.size > 5 * 1024 * 1024) return setMsg({ type: 'error', text: 'File must be under 5MB' });
    const fd = new FormData();
    fd.append('file', file);
    try {
      await api.post('/api/student/resume', fd);
      setMsg({ type: 'ok', text: 'Resume uploaded' });
      load();
    } catch (e2) { setMsg({ type: 'error', text: errMsg(e2) }); }
  };

  const view = async () => {
    try { const { data } = await api.get('/api/student/resume-url'); window.open(data.url, '_blank'); }
    catch (e) { setMsg({ type: 'error', text: errMsg(e) }); }
  };

  return (
    <div className="grid two">
      <form className="card" onSubmit={save}>
        <h3>Your profile</h3>
        <Msg m={msg} />
        <label>Full name<input required value={p.fullName || ''} onChange={set('fullName')} /></label>
        <label>College<input value={p.college || ''} onChange={set('college')} /></label>
        <label>Branch<input value={p.branch || ''} onChange={set('branch')} /></label>
        <label>Graduation year<input type="number" value={p.graduationYear || ''} onChange={set('graduationYear')} /></label>
        <label>CGPA (0–10)<input type="number" step="0.01" min="0" max="10" value={p.cgpa || ''} onChange={set('cgpa')} /></label>
        <label>Phone<input value={p.phone || ''} onChange={set('phone')} /></label>
        <label>Skills (comma separated)<input value={skills} onChange={(e) => setSkills(e.target.value)} placeholder="Java, Spring Boot, React" /></label>
        <button>Save profile</button>
      </form>
      <div className="card">
        <h3>Resume</h3>
        <p className="muted">{p.hasResume ? 'A resume is on file. Uploading again replaces it.' : 'Upload a PDF (max 5MB). You need a resume before you can apply.'}</p>
        <input type="file" accept="application/pdf" onChange={upload} />
        {p.hasResume && <p><button className="ghost" onClick={view}>View current resume</button></p>}
      </div>
    </div>
  );
}
