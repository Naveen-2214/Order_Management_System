import { createContext, useReducer, useContext, useState } from "react";
import { cartReducer } from "./CartReducer";

// Create the CartContext
const CartContext = createContext<any>(null);

// CartProvider component to wrap the app and provide cart state
export const CartProvider = ({ children }: any) => {
  const [state, dispatch] = useReducer(cartReducer, { cart: null });
  const [paymentType, setPaymentType] = useState<'COD' | 'CARD' | 'UPI'>('UPI');

  return (
    <CartContext.Provider value={{ state, dispatch, paymentType, setPaymentType }}>
      {children}
    </CartContext.Provider>
  );
};

export const useCartContext = () => useContext(CartContext);
