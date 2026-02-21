import axiosInstance from "./axiosInstance";
import {type CreateProduct } from "../types/type";

// API call to fetch products with pagination, search, and category filters
export const fetchProducts = async (page: number, search: string, category: string) => {
  try {
    const res = await axiosInstance.get(`/product/get`, {
      params: {
        page,
        search: search || "",
        category: category || ""
      }
    });
    console.log("Fetched products:", res.data);
    return res.data;
  } catch (error) {
    throw error;
  }
};

// API call to fetch product details by ID
export const getProductById = async (productId: string) => {
  try {
    const res = await axiosInstance.get(`/product/${productId}`);
    return res.data;
  } catch (error) {
    throw error;
  }
};

// API call to create a new product
export const createProduct = async (product: CreateProduct) => {
  try {
    const res = await axiosInstance.post('/product', product);
    return res.data;
  } catch (error) {
    throw error;
  }
};

// API call to update product details by ID
export const updateProductById = async (productId: string, product: CreateProduct) => {
  try {
    const res = await axiosInstance.patch(`/product/${productId}`, product);
    return res.data;
  } catch (error) {
    throw error;
  }
};

// API call to delete product by ID
export const deleteProductById = async (productId: string) => {
  try {
    const res = await axiosInstance.delete(`/product/${productId}`);
    return res.data;
  } catch (error) {
    throw error;
  }
};