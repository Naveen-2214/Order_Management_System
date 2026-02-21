import axiosInstance from "./axiosInstance";

// API call to get cart details for a customer
export const getCart = async (customerId: string) => {
  try {
    const res = await axiosInstance.get(`/cart/${customerId}`);
    return res.data;
  } catch (error) {
    throw error;
  }
}

// API call to add a product to the cart
export const addToCart = async (
  customerId: string,
  productId: string,
  quantity: number
) => {
  try {
    const res = await axiosInstance.post(
    `/cart/${customerId}/add/${productId}`,
    null,
    {
      params: {
        quantity
      }
    }
  );
    return res.data;
  } catch (error) {
    throw error;
  }
}

// API call to increase quantity of a product in the cart
export const removeFromCart = async (
  customerId: string,
  productId: string
) => {
  try {
    const res = await axiosInstance.delete(`/cart/${customerId}/remove/${productId}`);
    return res.data;
  } catch (error) {
    throw error;
  }
}

// API call to decrease quantity of a product in the cart
export const decreaseQuantity = async (
  customerId: string,
  productId: string,
  quantity: number
) => {
  try {
    const res = await axiosInstance.patch(`/cart/${customerId}/decrease/${productId}`, null,
    {
      params: {
        quantity
      }
    }
  );
    return res.data;
  } catch (error) {
    throw error;
  }
}

