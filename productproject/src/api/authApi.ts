import axiosInstance from './axiosInstance';

// API calls related to authentication
export const authApi = {
  // API call for login
  login: async (payload: { email: string; password: string }) => {
    try {
      const res = await axiosInstance.post('/auth/login', payload);
      console.log(res.data);
      return res.data;
    } catch (error: any) {
      throw error;
    }
  },

  // API call for customer registration
  registerCustomer: async (payload: { name: string; email: string; phoneNumber: string; address: string; password: string }) => {
    try {
      const res = await axiosInstance.post('/auth/register/customer', payload);
      return res.data;
    } catch (error: any) {
      throw error;
    }
  },

  // API call for delivery boy registration
  registerDeliveryBoy: async (payload: { name: string; email: string; phoneNumber: string; address: string; password: string }) => {
    try {
      const res = await axiosInstance.post('/auth/register/delivery-boy', payload);
      return res.data;
    } catch (error: any) {
      throw error;
    }
  },

  // API call for admin registration
  registerAdmin: async (payload: { name: string; email: string; phoneNumber: string; address: string; password: string }) => {
    try {
      const res = await axiosInstance.post('/auth/register/admin', payload);
      return res.data;
    } catch (error: any) {
      throw error;
    }
  }
};

export default authApi;
