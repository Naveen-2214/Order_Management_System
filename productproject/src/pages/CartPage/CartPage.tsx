import { useState, useEffect } from "react";
import { useCart } from "../../hooks/useCart";
import { useCartContext } from "../../context/CartContext";
import type { CartItems } from "../../types/type";
import { CartItem } from "../../components/CartItem/CartItem";
import './CartPage.css'
import { useNavigate } from "react-router";

// Function to get user details from local storage
const getUserId = () => {
    const user = localStorage.getItem("user");
    if (user) {
        const userObj = JSON.parse(user);
        return userObj.customerId;
    }
}

// Cart Page Component
const CartPage = () => {
    const [showCheckoutDialog, setShowCheckoutDialog] = useState(false);
    const [showPaymentDialog, setShowPaymentDialog] = useState(false);
    const { state, paymentType, setPaymentType } = useCartContext();
    const { loadCart, removeItem, increase, decrease, buyProduct, checkoutAll } = useCart(getUserId());
    const navigate = useNavigate();
    
    // Load cart when component mounts
    useEffect(() => {
        loadCart();
    }, [loadCart]);

    if (!state.cart) return (
        <div className="cart-page-container">
            <div className="loading-state">
                <div className="loading-spinner"></div>
                <p>Loading your cart...</p>
            </div>
        </div>
    );

    // Handle payment action
    const handlePayment = () => {
        setShowCheckoutDialog(true);
    }

    // Handle checkout confirmation
    const handleCheckoutConfirm = () => {
        if (paymentType === 'COD') {
            checkoutAll(paymentType);
            setShowCheckoutDialog(false);
        } else {
            setShowPaymentDialog(true);
        }
    }

    // Handle final payment
    const handleFinalPayment = () => {
        checkoutAll(paymentType);
        setShowPaymentDialog(false);
        setShowCheckoutDialog(false);
    }

    return (
        <div className="cart-page-container">
            <div className="cart-header">
                <h1 className="cart-title">
                    🛒 Your Shopping Cart
                </h1>
            </div>

            {(state.cart.items.length === 0 ? (
                <div className="empty-cart">
                    <div className="empty-cart-icon">🛒</div>
                    <h2>Your cart is empty</h2>
                    <p>Add some products to get started with your shopping!</p>
                    <button className="shop-now-btn" onClick={() => navigate('/home')}>
                        Continue Shopping
                    </button>
                </div>
            ) : (
                <div className="cart-content">
                    <div className="cart-items-section">
                        <div className="cart-items-header">
                            <h3>Cart Items</h3>
                            <span className="items-count">{state.cart.items.length} item{state.cart.items.length !== 1 ? 's' : ''}</span>
                        </div>
                        <div className="cart-items-list">
                            {state.cart.items.map((item: CartItems) => (
                                <CartItem
                                    key={item.productId}
                                    onIncreaseQuantity={() => increase(item.productId)}
                                    cartItem={item}
                                    onRemoveItem={() => removeItem(item.productId)}
                                    onDecreaseQuantity={() => decrease(item.productId)}
                                    onBuyProduct={(paymentType) => buyProduct(item.productId, item.quantity, paymentType)}
                                />
                            ))}
                        </div>
                    </div>

                    <div className="cart-summary-section">
                        <div className="cart-summary">
                            <div className="summary-header">
                                <h3>Order Summary</h3>
                            </div>

                            <div className="summary-breakdown">
                                <div className="summary-row">
                                    <span className="summary-label">Subtotal ({state.cart.items.length} items)</span>
                                    <span className="summary-value">₹{(Number(state.cart.totalPrice) - 20).toFixed(2)}</span>
                                </div>
                                <div className="summary-row">
                                    <span className="summary-label">Shipping</span>
                                    <span className="summary-value">₹20.00</span>
                                </div>
                                <div className="total-row">
                                    <span className="summary-label">Total</span>
                                    <span className="summary-value">₹{state.cart.totalPrice.toFixed(2)}</span>
                                </div>
                            </div>

                            <div className="payment-section">
                                <label className="payment-label">Payment Method</label>
                                <select
                                    className="payment-select"
                                    value={paymentType}
                                    onChange={(e) => setPaymentType(e.target.value as typeof paymentType)}
                                >
                                    <option value="COD">💵 Cash on Delivery</option>
                                    <option value="CARD">💳 Credit/Debit Card</option>
                                    <option value="UPI">📱 UPI</option>
                                </select>
                            </div>

                            <button className="checkout-btn" onClick={() => handlePayment()}>
                                <span className="checkout-icon">🔒</span>
                                Proceed to Checkout
                            </button>
                        </div>
                    </div>
                </div>
            ))}

            {(showCheckoutDialog && state.cart) &&
                <div className="cart-checkout-modal">
                    <div className="checkout-content">
                        <h2>Checkout Summary</h2>
                        <div className="checkout-items-summary">
                            <h3>Your Order ({state.cart.items.length} item{state.cart.items.length !== 1 ? 's' : ''})</h3>
                            <div className="checkout-items-list">
                                {state.cart.items.map((item: CartItems) => (
                                    <div key={item.productId} className="checkout-item">
                                        <img src={item.imageUrl} alt={item.title} className="checkout-item-image" />
                                        <div className="checkout-item-details">
                                            <h4>{item.title}</h4>
                                            <div className="checkout-item-meta">
                                                <span className="checkout-item-price">₹{item.price.toFixed(2)} each</span>
                                                <span className="checkout-item-quantity">Qty: {item.quantity}</span>
                                            </div>
                                            <div className="checkout-item-total">
                                                ₹{(item.price * item.quantity).toFixed(2)}
                                            </div>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        </div>
                        <div className="checkout-details">
                            <div className="checkout-payment-section">
                                <label className="checkout-payment-label">
                                    Payment Method: {paymentType}

                                </label>
                            </div>

                            <div className="checkout-price-breakdown">
                                <div className="checkout-price-row">
                                    <span>Subtotal ({state.cart.items.length} items):</span>
                                    <span>₹{(Number(state.cart.totalPrice) - 20).toFixed(2)}</span>
                                </div>
                                <div className="checkout-price-row">
                                    <span>Shipping:</span>
                                    <span>₹20.00</span>
                                </div>
                                <div className="checkout-price-row total">
                                    <span>Total:</span>
                                    <span>₹{state.cart.totalPrice.toFixed(2)}</span>
                                </div>
                            </div>
                        </div>

                        <div className="checkout-modal-actions">
                            <button className="checkout-cancel-btn" onClick={() => setShowCheckoutDialog(false)}>
                                Cancel
                            </button>
                            <button className="checkout-confirm-btn" onClick={handleCheckoutConfirm}>
                                {paymentType === 'COD' ? 'Place Order' : 'Proceed to Payment'}
                            </button>
                        </div>
                    </div>
                </div>
            }
            {showPaymentDialog && (
                <div className="cart-payment-modal">
                    <div className="payment-content">
                        <h2>Complete Payment</h2>
                        <p>Payment Method: {paymentType}</p>
                        <div className="payment-buttons">
                            <button onClick={() => setShowPaymentDialog(false)}>Cancel</button>
                            <button onClick={handleFinalPayment}>Pay</button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default CartPage;