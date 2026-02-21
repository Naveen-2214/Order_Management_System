export const cartReducer = (state: any, action: any) => {
  switch (action.type) {
    case "SET_CART":
      return { ...state, cart: action.payload };
    
    case "ADD_ITEM":
      return { ...state, cart: action.payload };
    
    case "REMOVE_ITEM":
      return { ...state, cart: action.payload };
    
    case "INCREASE_QUANTITY":
      return { ...state, cart: action.payload };
    
    case "DECREASE_QUANTITY":
      return { ...state, cart: action.payload };
    
    case "CHECKOUT":
      return { ...state, cart: action.payload };
    
    case "BUY_PRODUCT":
      return { ...state, cart: action.payload };
    
    default:
      return state;
  }
};
