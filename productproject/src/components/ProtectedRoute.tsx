import { Navigate } from 'react-router';
import { useAuth } from '../context/AuthContext';
import LoginPage from '../pages/LoginPage/LoginPage';
import type { ReactNode } from 'react';
import RegisterPage from '../pages/RegisterPage/RegisterPage';

// Define the props for the ProtectedRoute component
type Props = {
  allowedRoles?: string[];
  children?: ReactNode;
};

// ProtectedRoute component to guard routes based on authentication and roles
export const ProtectedRoute = ({ allowedRoles, children }: Props) => {
  const { token, user } = useAuth();

  if (!token) {
    return <Navigate to="/" replace />;
  }

  if (allowedRoles && user && !allowedRoles.includes(user.role || '')) {
    // Redirect to appropriate page based on user role
    if (user.role === 'ADMIN') {
      return <Navigate to="/admin" replace />;
    } else if (user.role === 'DELIVERY_AGENT') {
      return <Navigate to="/agent" replace />;
    } else {
      return <Navigate to="/home" replace />;
    }
  }

  return <>{children}</>;
};

// Login component to redirect authenticated users away from the login page
export const Login = () => {
  const { token, user } = useAuth();

  if (token && user) {
    if (user.role === 'ADMIN') {
      return <Navigate to="/admin" replace />;
    } else if (user.role === 'DELIVERY_AGENT') {
      return <Navigate to="/agent" replace />;
    } else {
      return <Navigate to="/home" replace />;
    }
  }
  return <LoginPage />;
}

// Register component to redirect authenticated users away from the register page
export const Register = () => {
  const { token, user } = useAuth();

  if (token && user) {
    if (user.role === 'ADMIN') {
      return <Navigate to="/admin" replace />;
    } else if (user.role === 'DELIVERY_AGENT') {
      return <Navigate to="/agent" replace />;
    } else {
      return <Navigate to="/home" replace />;
    }
  }
  return <RegisterPage />;
}