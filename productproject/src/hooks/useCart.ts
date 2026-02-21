import { useCallback } from "react";
import { getCart, addToCart, removeFromCart, decreaseQuantity } from "../api/cartApi";
import { useCartContext } from "../context/CartContext";
import { buyOneProduct, buyAllProducts } from "../api/orderApi";
import type { PaymentType } from "../types/type";

// Custom hook to manage cart operations
export const useCart = (customerId: string) => {
  const { dispatch } = useCartContext();

  // Load cart data
  const loadCart = useCallback(async () => {
    try {
      const cart = await getCart(customerId);
      dispatch({ type: "SET_CART", payload: cart });
    } catch (error) {
      console.error("Error loading cart:", error);
      // Perhaps set empty cart
      dispatch({ type: "SET_CART", payload: { customerId, items: [], totalPrice: 0 } });
    }
  }, [customerId, dispatch]);

  // Add item to cart
  const addItem = useCallback(async (productId: string) => {
    try {
      const cart = await addToCart(customerId, productId, 1);
      alert("Successfully Added to cart")
      dispatch({ type: "ADD_ITEM", payload: cart });
    } catch (error) {
      console.error("Error adding to cart:", error);
      alert("Failed to add to cart");
    }
  }, [customerId, dispatch]);

  // Increase item quantity
  const increase = useCallback(async (productId:  string) => {
    const cart = await addToCart(customerId, productId, 1);
    dispatch({type: "INCREASE_QUANTITY", payload: cart})
  }, [customerId, dispatch])

  // Decrease item quantity
  const decrease = useCallback(async (productId: string) => {
    const cart = await decreaseQuantity(customerId, productId, 1)
    dispatch({type: "DECREASE_QUANTITY", payload: cart});
  }, [customerId, dispatch])

  // Remove item from cart
  const removeItem = useCallback(async (productId: string) => {
    if (confirm("Do you want to remove the item from the cart?")) {
      const cart = await removeFromCart(customerId, productId);
      dispatch({ type: "REMOVE_ITEM", payload: cart });
    }
  }, [customerId, dispatch]);

  // Buy a specific product
  const buyProduct = useCallback(async (productId: string, quantity: number, paymentType: PaymentType) => {
    const cart = await buyOneProduct(customerId, productId, quantity, paymentType);
    dispatch({type: "BUY_PRODUCT", payload: cart});
  }, [customerId, dispatch])

  // Checkout all products in cart
  const checkoutAll = useCallback(async (paymentType: PaymentType) => {
    await buyAllProducts(customerId, paymentType);
    alert("Successfully Ordered")
    loadCart();
  }, [customerId, loadCart])

  return { loadCart, addItem, removeItem, increase, decrease, buyProduct, checkoutAll };
};
