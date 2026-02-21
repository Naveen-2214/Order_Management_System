import { NavLink, useNavigate } from 'react-router';
import './Navbar.css';
import { useAuth } from '../../context/AuthContext';
import ProfileMenu from '../ProfileMenu/ProfileMenu';
import { MdOutlineShoppingCart } from "react-icons/md";

// Navbar Component
const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  return (
    <header className="header">
      <div className="header-content">
        <h1>ScrollMart</h1>
        
        <nav className="nav">
          {user?.role === 'CUSTOMER' && (
            <>
              <NavLink to="/home" className="nav-link">Home</NavLink>
              <NavLink to="/cart" className="cart-icon-container">
                <MdOutlineShoppingCart className='cart-icon' />
              </NavLink>
              <ProfileMenu />
            </>
          )}
          {user?.role === 'ADMIN' && (
            <>
            <NavLink to="/admin" className="nav-link">Dashboard</NavLink>
            <NavLink to="/admin/products" className="nav-link">Products</NavLink>
            <NavLink to="/admin/orders" className="nav-link">Orders</NavLink>
            <button className="nav-logout" onClick={() => { logout(); navigate("/", { replace: true }); }}>Logout</button>
            </>
          )}
          {user?.role === 'DELIVERY_AGENT' && (
            <>
            <NavLink to="/agent" className="nav-link">Agent</NavLink>
            <ProfileMenu />
            </>
          )}
          {!user && (
            <>
              <NavLink to="/" className="nav-link">Login</NavLink>
              <NavLink to="/register" className="nav-link">Register</NavLink>
            </>
          )}
        </nav>
      </div>
    </header>
  );
};

export default Navbar;

