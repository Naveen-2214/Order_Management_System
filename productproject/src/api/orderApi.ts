import axiosInstance from "./axiosInstance";
import type { PaymentType } from "../types/type";

// API call to buy a single product
export const buyOneProduct = async (
  customerId: string,
  productId: string,
  quantity: number,
  paymentType: PaymentType
) => {
  try {
    const res = await axiosInstance.post(`/order/${customerId}/checkout/${productId}`, null, {
      params: { quantity, paymentType }
    });
    console.log("Bought product:", res.data);
    return res.data;
  } catch (error) {
    console.error("Error buying product:", error);
    throw error;
  }
}

// API call to buy all products in the cart
export const buyAllProducts = async (customerId: string, paymentType: PaymentType) => {
  try {
    const res = await axiosInstance.post(`/order/${customerId}/checkout/all`, null, {
      params: { paymentType }
    });
    return res.data;
  } catch (error) {
    console.error("Error buying product:", error);
    throw error;
  }
}

// API call to get all orders for a customer
export const getOrders = async (customerId: string) => {
  try {
    return (await axiosInstance.get(`/order/customerId/${customerId}`)).data;
  } catch (error) {
    console.error("Error fetching orders:", error);
    throw error;
  }
};

// API call to get order details by ID
export const getOrderById = async (orderId: string) => {
  try {
    return (await axiosInstance.get(`/order/${orderId}`)).data;
  } catch (error) {
    console.error("Error fetching order:", error);
    throw error;
  }
};

// API call to cancel orders
export const cancelOrders = async (orderId: string) => {
  try {
    return (await axiosInstance.patch(`/order/${orderId}/cancel`)).data;
  } catch (error) {
    console.error("Error canceling order:", error);
    throw error;
  }
};

// API call to ship orders
export const returnOrders = async (orderId: string) => {
  try {
    return (await axiosInstance.patch(`/order/${orderId}/return`)).data;
  } catch (error) {
    console.error("Error returning order:", error);
    throw error;
  }
};

// API call to pack orders
export const packOrders = async (orderId: string) => {
  try {
    return (await axiosInstance.patch(`/order/${orderId}/pack`)).data;
  } catch (error) {
    console.error("Error packing order:", error);
    throw error;
  }
};
  
// API call to deliver orders
export const deliverOrders = async (orderId: string) => {
  try {
    return (await axiosInstance.patch(`/order/${orderId}/deliver`)).data;
  } catch (error) {
    console.error("Error delivering order:", error);
    throw error;
  }
};

// API call to get all orders
export const getAllOrders = async () => {
  try {
    const res = await axiosInstance.get(`/order`);
    console.log("Fetched all orders:", res.data);
    return res.data;
  } catch (error) {
    console.error("Error fetching all orders:", error);
    throw error;
  }
};

// API call to assign agent to order
export const assignAgentToOrder = async (orderId: string, agentId: string) => {
    try {
        const res = await axiosInstance.patch(`/order/${orderId}/agentAssign/${agentId}`);
        console.log("Assigned agent to order:", res.data);
        return res.data;
    } catch (error) {
        console.error("Error assigning agent to order:", error);
        throw error;
    }
}