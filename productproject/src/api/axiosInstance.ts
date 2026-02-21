import axios from "axios";

// Create an Axios instance with default configurations
const axiosInstance = axios.create({
  baseURL: "http://localhost:8080",
  headers: {
    "Content-Type": "application/json",
    Accept: "application/json",
    withCredentials: true,
  }
});

// Function to set the Authorization token in Axios headers
export const setAuthToken = (token: string | null) => {
  if (token) {
    axiosInstance.defaults.headers.common['Authorization'] = `Bearer ${token}`;
  } else {
    delete axiosInstance.defaults.headers.common['Authorization'];
  }
};

try {
  const t = localStorage.getItem('token');
  if (t) setAuthToken(t);
} catch (e: any) {
  throw e;
}

export default axiosInstance;
