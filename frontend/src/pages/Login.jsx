import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, { errMsg } from '../api';
import { useAuth, homeFor } from '../auth.jsx';
import { Msg } from '../ui.jsx';

export default function Login() {
  const [f, setF] = useState({ email: '', password: '' });
  const [msg, setMsg] = useState(null);
  const { login } = useAuth();
  const nav = useNavigate();

  const submit = async (e) => {
    e.preventDefault();
    try {
      const { data } = await api.post('/api/auth/login', f);
      login(data);
      nav(homeFor(data.role));
    } catch (err) { setMsg({ type: 'error', text: errMsg(err) }); }
  };

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>Log in</h2>
      <Msg m={msg} />
      <label>Email<input type="email" required value={f.email} onChange={(e) => setF({ ...f, email: e.target.value })} /></label>
      <label>Password<input type="password" required value={f.password} onChange={(e) => setF({ ...f, password: e.target.value })} /></label>
      <button>Log in</button>
      <p>New here? <Link to="/register">Create an account</Link></p>
    </form>
  );
}
