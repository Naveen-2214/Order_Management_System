import { createContext, useContext, useEffect, useState } from 'react';
import authApi from '../api/authApi';
import { setAuthToken } from '../api/axiosInstance';
import { updateCustomerProfileApi } from '../api/customerApi';
import { updateAgentProfileApi } from '../api/agentApi';
import type { CustomerData, AgentData, AdminData, updateProfilePayload } from '../types/type';

// Define the shape of the AuthContext
type AuthContextType = {
  user: CustomerData | AgentData | AdminData | null;
  token: string | null;
  login: (email: string, password: string) => Promise<string>;
  register: (name: string, email: string, phoneNumber: string, password: string, role: string, address?: string) => Promise<any>;
  logout: () => void;
  updateProfile: (id: string, updatedData: updateProfilePayload) => void;
};

// Create the AuthContext
const AuthContext = createContext<AuthContextType | null>(null);

// AuthProvider component to wrap the app and provide auth state
export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
  const [user, setUser] = useState<CustomerData | AgentData | AdminData | null>(() => {
    const u = localStorage.getItem('user');
    return u ? JSON.parse(u) : null;
  });
  const [token, setToken] = useState<string | null>(() => {
    return localStorage.getItem('token');
  });

  // Log token changes for debugging
  useEffect(() => {
    if (token) {
      console.log(token)
    }
  }, [token]);

  // Function to handle user login
  const login = async (email: string, password: string) => {
    try {
      const response = await authApi.login({ email, password });
      const { token, role, user } = response;

      setToken(token);
      setAuthToken(token);

      setUser(user);
      localStorage.setItem('token', token);
      localStorage.setItem('user', JSON.stringify(user));

      return role; // Return role for navigation
    } catch (error: any) {
      console.log('Login failed:', error);
      throw error;
    }
  };

  // Function to handle user registration
  const register = async (name: string, email: string, phoneNumber: string, password: string, role: string, address?: string) => {
    const payload = { name, email, phoneNumber, address: address || '', password };

    if (role === 'CUSTOMER') {
      return await authApi.registerCustomer(payload);
    } else if (role === 'DELIVERY_AGENT') {
      return await authApi.registerDeliveryBoy(payload);
    } else if (role === 'ADMIN') {
      return await authApi.registerAdmin(payload);
    } else {
      throw new Error('Invalid role');
    }
  };

  // Function to handle user logout
  const logout = () => {
    setToken(null);
    setAuthToken(null);
    setUser(null);
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  };

  // Function to update user profile
  const updateProfile = async (id: string, updatedData: updateProfilePayload) => {
    try {
      if (updatedData?.role === "CUSTOMER") {
        const updatedProfile = await updateCustomerProfileApi(id, updatedData);
        setUser({...updatedProfile, role: "CUSTOMER"});
        localStorage.setItem("user", JSON.stringify({...updatedProfile, role: "CUSTOMER"}));

      } else if (updatedData && updatedData.role === "DELIVERY_AGENT") {
        const updatedProfile = await updateAgentProfileApi(id, updatedData);
        setUser({...updatedProfile, role: "DELIVERY_AGENT"});
        localStorage.setItem("user", JSON.stringify({...updatedProfile, role: "DELIVERY_AGENT"}));
      }
    } catch (error) {
      throw error;
    }
};


  return (
    <AuthContext.Provider value={{ user, token, login, register, logout, updateProfile }}>
      {children}
    </AuthContext.Provider>
  );
};

// Custom hook to use the AuthContext
export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
};

export default AuthContext;
