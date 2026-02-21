import type { updateProfilePayload } from "../types/type";
import axiosInstance from "./axiosInstance";

// API call to register a new agent
export const agentRegisterApi = async (payload: { name?: string; email?: string; phoneNumber: string; address: string; password: string; }) => {
    try {
      const res = await axiosInstance.post('/agent', payload);
      return res.data;
    } catch (error: any) {
        alert(error.response?.data.message);
        throw error;
    }
}

// API call to fetch all active agents
export const fetchActiveAgetns = async () => {
    try {
        const res = await axiosInstance.get('/agent/activeAgents');
        return res.data;
    } catch (error) {
        throw error;
    }
}

// API call to update agent status to inactive
export const updateAgentStatus = async (agentId: string) => {
    try {
        const res = await axiosInstance.patch(`/agent/inactive/${agentId}`);
        console.log("Agent status updated:", res.data);
        return res.data;
    } catch (error) {
        throw error;
    }
}

// API call to fetch agent details by ID
export const fetchAssignedOrders = async (agentId: string) => {
    try {
        const res = await axiosInstance.get(`/order/assigned/${agentId}`);
        return res.data;
    } catch (error) {
        console.error("Error fetching agent by ID:", error);
        throw error;
    }
}

// API call to return orders
export const shipOrders = async (orderId: string) => {
  try {
    return (await axiosInstance.patch(`/order/${orderId}/ship`)).data;
  } catch (error) {
    console.error("Error shipping order:", error);
    throw error;
  }
};

// API call to deliver orders
export const deliverOrder = async (orderId: string) => {
    try {
        const res = await axiosInstance.patch(`/order/${orderId}/deliver`);
        return res.data;
    } catch (error) {
        console.error("Error delivering order:", error);
        throw error;
    }
}

// API call to update agent profile
export const updateAgentProfileApi = async (agentId: string, payload: updateProfilePayload) => {
    try {
        console.log("Updating agent profile with payload:", payload);
        const res = await axiosInstance.patch(`/agent/${agentId}`, payload);
        console.log("Update response:", res);
        return res.data;
    } catch (error) {
        console.error("Error updating agent profile:", error);
        throw error;
    }
}