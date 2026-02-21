import { useState } from 'react';
import { NavLink, useNavigate } from 'react-router';
import { useAuth } from '../../context/AuthContext';
import './LoginPage.css';
import { FaRegEye, FaRegEyeSlash } from 'react-icons/fa';

// Login Page Component
const LoginPage = () => {
  const [loginId, setLoginId] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [show, setShow] = useState(false);
  const navigate = useNavigate();
  const { login } = useAuth();

  // Handle form submission
  const handleSubmit = async (e: any) => {
    e.preventDefault();
    try {
      const userRole = await login(loginId, password);
      if (userRole === 'ADMIN') {
        navigate('/admin');
      } else if (userRole === 'DELIVERY_AGENT') {
        navigate('/agent');
      } else {
        navigate('/home');
      }
    } catch (err: any) {
      if (err.response?.data?.message) {
        setError(err.response.data.message);
      } else {
        setError(err.message);
      }
    }
  };

  return (
    <div className="login-page">
      <form className="login-form" onSubmit={handleSubmit}>
        <h2>Sign in</h2>
        {error && <div className="login-error">{error}</div>}
        <label>Email</label>
        <input type="text" value={loginId} onChange={(e) => setLoginId(e.target.value)} placeholder='Email' required />

        <label>Password</label>
        <div className="login-password-wrapper">
          <input
            type={show ? "text" : "password"}
            value={password}
            onChange={e => setPassword(e.target.value)}
            placeholder="Password"
            required
          />

          <span
            className="login-eye-icon"
            onClick={() => setShow(!show)}
            title={show ? "Hide password" : "Show password"}
          >
            {show ? <FaRegEyeSlash /> : <FaRegEye />}
          </span>
        </div>
        <button type="submit">Sign In</button>
        <p className="login-signup-text">
          Don't have an account? <NavLink className="login-signup-link" to="/register">Sign up</NavLink>
        </p>
      </form>
    </div>
  );
};

export default LoginPage;
