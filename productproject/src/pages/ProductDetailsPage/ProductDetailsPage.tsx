import { useParams, useNavigate } from 'react-router';
import { useEffect, useState } from 'react';
import type { PaymentType, Product } from '../../types/type';
import { getProductById } from '../../api/productApi';
import { useCart } from '../../hooks/useCart';
import { buyOneProduct } from '../../api/orderApi';
import './ProductDetailsPage.css';

// Function to get user ID from local storage
const getUserId = () => {
  const user = localStorage.getItem("user");
  if (user) {
    const userObj = JSON.parse(user);
    return userObj.customerId;
  }
  return null;
};

const ProductDetailsPage = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [product, setProduct] = useState<Product | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showCheckout, setShowCheckout] = useState(false);
  const [quantity, setQuantity] = useState(1);
  const [paymentType, setPaymentType] = useState<PaymentType>('UPI');
  const [showPaymentPopup, setShowPaymentPopup] = useState(false);
  const { addItem } = useCart(getUserId());

  useEffect(() => {
    const fetchProduct = async () => {
      if (!id) return;
      try {
        const data = await getProductById(id);
        setProduct(data);
      } catch (err) {
        setError('Failed to load product details');
      } finally {
        setLoading(false);
      }
    };
    fetchProduct();
  }, [id]);

  const handleAddToCart = () => {
    if (product) {
      addItem(product.productId);
    }
  };

  const handleBuyNow = () => {
    setShowCheckout(true);
  };

  const handleCheckout = async () => {
    if (!product) return;
    const customerId = getUserId();
    if (!customerId) {
      alert('User not logged in');
      return;
    }
    if (paymentType === 'COD') {
      await placeOrder();
    } else {
      setShowPaymentPopup(true);
    }
  };

  const placeOrder = async () => {
    try {
      await buyOneProduct(getUserId()!, product!.productId, quantity, paymentType);
      alert('Order placed successfully!');
      setShowCheckout(false);
    } catch (error) {
      alert('Failed to place order');
    }
  };

  const handlePay = () => {
    setShowPaymentPopup(false);
    placeOrder();
  };

  if (loading) return <div className="loading">Loading...</div>;
  if (error) return <div className="error">{error}</div>;
  if (!product) return <div className="error">Product not found</div>;

  return (
    <div className="product-details-page">
      <button className="back-button" onClick={() => navigate(-1)}>
        ← Back
      </button>
      <div className="product-details-container">
        <div className="product-image-section">
          <img src={product.imageUrl} alt={product.title} className="product-detail-image" />
        </div>
        <div className="product-info-section">
          <h1 className="product-title">{product.title}</h1>
          <p className="product-description">{product.description}</p>
          <div className="product-rating">Rating: {product.rating} ⭐</div>
          <div className="product-price">₹{product.price.toFixed(2)}</div>
          <div className="product-category">Category: {product.category}</div>
          <div className="product-quantity">Available: {product.quantity}</div>
          <div className="button-group">
            <button
              className="add-to-cart-detail-btn"
              onClick={handleAddToCart}
              disabled={product.quantity === 0}
            >
              {product.quantity === 0 ? 'Out of Stock' : 'Add to Cart'}
            </button>
            <button
              className="buy-now-btn"
              onClick={handleBuyNow}
              disabled={product.quantity === 0}
            >
              Buy Now
            </button>
          </div>
        </div>
      </div>

      {showCheckout && product && (
        <div className="cart-checkout-modal">
          <div className="checkout-content">
            <h2>Checkout Summary</h2>
              <div key={product.productId} className="checkout-item">
                <img src={product.imageUrl} alt={product.title} className="checkout-item-image" />
                <div className="checkout-item-details">
                  <h4>{product.title}</h4>
                  <p>₹{product.price.toFixed(2)} each</p>
                      <div className="quantity-controls">
                      <button className='quantity-button' onClick={() => setQuantity(Math.max(1, quantity - 1))}>-</button>
                      <span>{quantity}</span>
                      <button className='quantity-button' onClick={() => setQuantity(Math.min(product.quantity, quantity + 1))}>+</button>
                      </div>
                  <div className="checkout-item-total">
                    <span>Total: </span>
                    ₹{(product.price * quantity).toFixed(2)}
                  </div>
              </div>
            </div>
            <div className="checkout-details">
                    
                    <label>
                      Payment Type:
                      <select
                        className="payment-select"
                        value={paymentType}
                        onChange={(e) => setPaymentType(e.target.value as PaymentType)}
                      >
                        <option value="COD">💵 Cash on Delivery</option>
                        <option value="CARD">💳 Credit/Debit Card</option>
                        <option value="UPI">📱 UPI</option>
                      </select>
                    </label>
                  </div>
            <div className="checkout-details">
              <div className="checkout-price-breakdown">
                <div className="checkout-price-row">
                  <span>Subtotal:</span>
                  <span>₹{(product.price * quantity).toFixed(2)}</span>
                </div>
                <div className="checkout-price-row">
                  <span>Shipping:</span>
                  <span>₹20.00</span>
                </div>
                <div className="checkout-price-row total">
                  <span>Total:</span>
                  <span>₹{(product.price * quantity + 20).toFixed(2)}</span>
                </div>
              </div>
            </div>

            <div className="checkout-modal-actions">
              <button className="checkout-cancel-btn" onClick={() => setShowCheckout(false)}>
                Cancel
              </button>
              <button className="checkout-confirm-btn" onClick={handleCheckout}>
                {paymentType === 'COD' ? 'Place Order' : 'Proceed to Payment'}
              </button>
            </div>
          </div>
        </div>
      )}

      {showPaymentPopup && (
        <div className="payment-modal">
          <div className="payment-content">
            <h2>Complete Payment</h2>
            <p>Payment Method: {paymentType}</p>
            <p>Amount: ₹{(product!.price * quantity + 20).toFixed(2)}</p>
            <div className="payment-buttons">
              <button onClick={() => setShowPaymentPopup(false)}>Cancel</button>
              <button onClick={handlePay}>Pay</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default ProductDetailsPage;