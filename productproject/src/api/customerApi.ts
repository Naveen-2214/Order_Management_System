import axiosInstance from "./axiosInstance";

// API call to register a new customer
export const customerRegisterApi = async (payload: { name?: string; email?: string; phoneNumber: string; address: string; password: string; }) => {
    console.log('Registering customer with payload:', payload);
    try {
      const res = await axiosInstance.post('/customer', payload);
      console.log(res);
      return res.data;
    } catch (error: any) {
        console.error('Error during customer registration:', error);
        alert(error.response?.data.message);
        throw error;
    }
}

// API call to update customer profile
export const updateCustomerProfileApi = async (customerId: string, payload: { name?: string; email?: string; phoneNumber?: string; address?: string; password?: string; }) => {
    console.log(`Updating customer profile for ID: ${customerId} with payload:`, payload);
    try {
      const res = await axiosInstance.patch(`/customer/${customerId}`, payload);
      console.log('Update response:', res);
      return res.data;
    } catch (error: any) {
        console.error('Error during customer profile update:', error);
        alert(error.response?.data.message);
        throw error;
    }
}