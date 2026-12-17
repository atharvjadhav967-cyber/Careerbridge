import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, { errMsg } from '../api';
import { useAuth, homeFor } from '../auth.jsx';
import { Msg } from '../ui.jsx';

export default function Register() {
  const [f, setF] = useState({ role: 'STUDENT', name: '', email: '', password: '' });
  const [msg, setMsg] = useState(null);
  const { login } = useAuth();
  const nav = useNavigate();
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    if (f.password.length < 8) return setMsg({ type: 'error', text: 'Password must be at least 8 characters' });
    try {
      const { data } = await api.post('/api/auth/register', f);
      login(data);
      nav(homeFor(data.role));
    } catch (err) { setMsg({ type: 'error', text: errMsg(err) }); }
  };

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>Create your account</h2>
      <Msg m={msg} />
      <label>I am a
        <select value={f.role} onChange={set('role')}>
          <option value="STUDENT">Student</option>
          <option value="COMPANY">Company / recruiter</option>
        </select>
      </label>
      <label>{f.role === 'STUDENT' ? 'Full name' : 'Company name'}<input required value={f.name} onChange={set('name')} /></label>
      <label>Email<input type="email" required value={f.email} onChange={set('email')} /></label>
      <label>Password<input type="password" required minLength={8} value={f.password} onChange={set('password')} /></label>
      <button>Sign up</button>
      <p>Already registered? <Link to="/login">Log in</Link></p>
    </form>
  );
}
