import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { authService } from '../../services';
import toast from 'react-hot-toast';
import { Plus } from 'lucide-react';
import './Auth.css';

const ROLES = ['PHARMACIST', 'MANAGER', 'ADMIN'];

export default function Signup() {
  const [form, setForm] = useState({ username: '', email: '', password: '', role: 'PHARMACIST' });
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await authService.signup(form);
      const { token, ...userData } = res.data.data;
      login(userData, token);
      toast.success('Account created!');
      navigate('/');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Signup failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-bg"><div className="auth-grid" /></div>
      <div className="auth-card animate-in">
        <div className="auth-logo">
          <div className="auth-logo-icon"><Plus size={20} strokeWidth={3} /></div>
          <span>PharmaCare</span>
        </div>
        <h1 className="auth-title">Create account</h1>
        <p className="auth-sub">Join your pharmacy management system</p>

        <form onSubmit={handleSubmit} className="auth-form">
          {['username', 'email', 'password'].map(field => (
            <div className="form-group" key={field}>
              <label className="form-label">{field.charAt(0).toUpperCase() + field.slice(1)}</label>
              <input
                className="form-input"
                type={field === 'password' ? 'password' : field === 'email' ? 'email' : 'text'}
                placeholder={`Enter ${field}`}
                value={form[field]}
                onChange={e => setForm(f => ({ ...f, [field]: e.target.value }))}
                required
              />
            </div>
          ))}

          <div className="form-group">
            <label className="form-label">Role</label>
            <select
              className="form-input"
              value={form.role}
              onChange={e => setForm(f => ({ ...f, role: e.target.value }))}
            >
              {ROLES.map(r => <option key={r} value={r}>{r}</option>)}
            </select>
          </div>

          <button className="btn btn-primary auth-btn" type="submit" disabled={loading}>
            {loading ? <span className="spinner" style={{ width: 16, height: 16 }} /> : 'Create Account'}
          </button>
        </form>

        <p className="auth-switch">Have an account? <Link to="/login">Sign in</Link></p>
      </div>
    </div>
  );
}
