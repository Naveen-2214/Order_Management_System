import { useState } from 'react';
import { NavLink, useNavigate } from 'react-router';
import { useAuth } from '../../context/AuthContext';
import './RegisterPage.css';
import { FaRegEye, FaRegEyeSlash } from 'react-icons/fa';


// Register Page Component
const RegisterPage = () => {
  const [phoneNumber, setPhoneNumber] = useState<string>('');
  const [name, setName] = useState<string>('');
  const [email, setEmail] = useState<string>('');
  const [password, setPassword] = useState<string>('');
  const [address, setAddress] = useState<string>('');
  const [confirmPassword, setConfirmPassword] = useState<string>('');
  const [role, setRole] = useState<'CUSTOMER' | 'DELIVERY_AGENT' | 'ADMIN'>('CUSTOMER');
  const [error, setError] = useState<string | null>(null);
  const [show, setShow] = useState<boolean>(false);
  const navigate = useNavigate();
  const { register } = useAuth();

  // Handle form submission
  const handleSubmit = async (e: any) => {
    e.preventDefault();
    setError(null);
    try {
      if (password !== confirmPassword) {
        setError('Passwords do not match');
        return;
      }
      await register(name, email, phoneNumber, password, role, address);
      alert("Successfully Registered")
      navigate('/');
    } catch (err: any) {
      setError(err?.response.data.message || 'Register failed');
    }
  };

  return (
    <div className="login-page">
      <form className="login-form" onSubmit={handleSubmit}>
        <h2>Register</h2>
        {error && <div className="error-message">{error}</div>}
        <label>Name</label>
        <input value={name} onChange={e => setName(e.target.value)} placeholder='Name' required />

        <label>Email</label>
        <input type="email" value={email} onChange={e => setEmail(e.target.value)} placeholder='Email' required />

        <label>Phone Number</label>
        <input type="phone" value={phoneNumber} onChange={e => setPhoneNumber(e.target.value)} placeholder='PhoneNumber' required />

        <label>Address</label>
        <input type='text' value={address} onChange={e => setAddress(e.target.value)} placeholder='Address' required />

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

        <label>Confirm Password</label>
        <input type="text" value={confirmPassword} onChange={e => setConfirmPassword(e.target.value)} placeholder='Confirm Password' required />

        <label>Role</label>
        <select value={role} onChange={(e) => setRole(e.target.value as 'CUSTOMER' | 'DELIVERY_AGENT' | 'ADMIN')}>
          <option value="CUSTOMER">Customer</option>
          <option value="DELIVERY_AGENT">Delivery Agent</option>
          {/* <option value="ADMIN">Admin</option> */}
        </select>

        <button type="submit">Sign Up</button>
        <p className="login-signup-text">
          Already have an account? <NavLink className="login-signup-link" to="/">Sign in</NavLink>
        </p>
      </form>
    </div>
  );
};

export default RegisterPage;
