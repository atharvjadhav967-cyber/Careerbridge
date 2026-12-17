import { Navigate, Route, Routes, Link } from 'react-router-dom';
import { useAuth, homeFor } from './auth.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import Student from './pages/Student.jsx';
import Company from './pages/Company.jsx';
import Admin from './pages/Admin.jsx';

function Guard({ role, children }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (user.role !== role) return <Navigate to={homeFor(user.role)} replace />;
  return children;
}

export default function App() {
  const { user, logout } = useAuth();
  return (
    <>
      <header className="nav">
        <Link to="/" className="brand">CareerBridge</Link>
        {user && (
          <div className="nav-right">
            <span>{user.name} <small>({user.role.toLowerCase()})</small></span>
            <button className="ghost" onClick={logout}>Log out</button>
          </div>
        )}
      </header>
      <main className="container">
        <Routes>
          <Route path="/" element={<Navigate to={user ? homeFor(user.role) : '/login'} replace />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/student" element={<Guard role="STUDENT"><Student /></Guard>} />
          <Route path="/company" element={<Guard role="COMPANY"><Company /></Guard>} />
          <Route path="/admin" element={<Guard role="ADMIN"><Admin /></Guard>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  );
}
