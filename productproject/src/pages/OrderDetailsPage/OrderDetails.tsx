import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router";
import { getOrderById } from "../../api/orderApi";
import { FaArrowLeft, FaMapMarkerAlt, FaPhone, FaUser, FaCalendarAlt, FaTruck, FaCheckCircle, FaClock, FaBoxOpen, FaShoppingBag, FaTimes, FaUndo } from 'react-icons/fa';
import type { Order as OrderType, OrderItem } from "../../types/type";
import './OrderDetails.css';

// Order Details Component
const OrderDetails = () => {
  const { orderId } = useParams();
  const navigate = useNavigate();
  const [order, setOrder] = useState<OrderType | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<any>(null);

  // Fetch order details when component mounts or orderId changes
  useEffect(() => {
    if (!orderId) return;
    setLoading(true);
    getOrderById(orderId)
      .then((o) => setOrder(o))
      .catch((e) => setError(e))
      .finally(() => setLoading(false));
  }, [orderId]);

  // Get status info with icon and color
  const getStatusInfo = (status: string) => {
    switch (status) {
      case 'PLACED':
        return { color: '#007bff', icon: <FaClock />, text: 'Order Placed', description: 'Your order has been confirmed and is being processed.' };
      case 'PACKED':
        return { color: '#ffc107', icon: <FaBoxOpen />, text: 'Order Packed', description: 'Your order has been packed and is ready for shipping.' };
      case 'SHIPPED':
        return { color: '#17a2b8', icon: <FaTruck />, text: 'Order Shipped', description: 'Your order is on the way to your delivery address.' };
      case 'DELIVERED':
        return { color: '#28a745', icon: <FaCheckCircle />, text: 'Delivered', description: 'Your order has been successfully delivered.' };
      case 'CANCELLED':
        return { color: '#dc3545', icon: <FaTimes />, text: 'Cancelled', description: 'This order has been cancelled.' };
      case 'RETURNED':
        return { color: '#6c757d', icon: <FaUndo />, text: 'Returned', description: 'This order has been returned.' };
      default:
        return { color: '#6c757d', icon: <FaShoppingBag />, text: status, description: '' };
    }
  };

  // Loading state
  if (loading) {
    return (
      <div className="order-details-page">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>Loading order details...</p>
        </div>
      </div>
    );
  }

  // Error state
  if (error) {
    return (
      <div className="order-details-page">
        <div className="error-container">
          <h2>Order Not Found</h2>
          <p>{error.message || "Unable to load order details."}</p>
          <button onClick={() => navigate(-1)} className="back-btn">
            <FaArrowLeft /> Go Back
          </button>
        </div>
      </div>
    );
  }

  // No order found
  if (!order) {
    return (
      <div className="order-details-page">
        <div className="error-container">
          <h2>Order Not Found</h2>
          <p>The order you're looking for doesn't exist.</p>
          <button onClick={() => navigate(-1)} className="back-btn">
            <FaArrowLeft /> Go Back
          </button>
        </div>
      </div>
    );
  }

  const statusInfo = getStatusInfo(order.orderStatus);

  return (
    <div className="order-details-page">
      <div className="order-details-container">
        {/* Header */}
        <div className="order-header">
          <button onClick={() => navigate(-1)} className="back-button">
            <FaArrowLeft /> Back to Orders
          </button>
          <div className="order-title">
            <h1><FaShoppingBag /> Order Details</h1>
            <p className="order-id">Order ID: {order.orderId}</p>
          </div>
        </div>

        {/* Order Status Card */}
        <div className="status-card">
          <div className="status-header">
            <div className="status-icon" style={{ color: statusInfo.color }}>
              {statusInfo.icon}
            </div>
            <div className="status-info">
              <h3 style={{ color: statusInfo.color }}>{statusInfo.text}</h3>
              <p>{statusInfo.description}</p>
            </div>
          </div>
          <div className="order-date">
            <FaCalendarAlt />
            <span>Ordered on {new Date().toLocaleDateString('en-IN', {
              year: 'numeric',
              month: 'long',
              day: 'numeric'
            })}</span>
          </div>
        </div>

        {/* Order Items */}
        <div className="order-section">
          <h2>Order Items</h2>
          <div className="order-items">
            {(order.items || []).map((item: OrderItem) => (
              <div key={item.productId} className="order-item-card">
                <div className="item-image">
                  <img src={item.imageUrl} alt={item.title} />
                </div>
                <div className="item-details">
                  <h4>{item.title}</h4>
                  <div className="item-meta">
                    <span className="quantity">Qty: {item.quantity}</span>
                    <span className="price">₹{(item.price * item.quantity).toFixed(2)}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Order Summary */}
        <div className="order-summary">
          <h2>Order Summary</h2>
          <div className="summary-details">
            <div className="summary-row">
              <span>Subtotal</span>
              <span>₹{(order.totalPrice - 20).toFixed(2)}</span>
            </div>
            <div className="summary-row">
              <span>Shipping</span>
              <span className="free-shipping">₹20</span>
            </div>
            <div className="summary-row total">
              <span>Total</span>
              <span className="total-amount">₹{order.totalPrice.toFixed(2)}</span>
            </div>
          </div>
        </div>

        {/* Delivery Information */}
        <div className="delivery-info">
          <h2>Delivery Information</h2>
          <div className="info-grid">
            <div className="info-item">
              <FaUser className="info-icon" />
              <div>
                <label>Customer Name</label>
                <p>{order.customerName}</p>
              </div>
            </div>
            <div className="info-item">
              <FaMapMarkerAlt className="info-icon" />
              <div>
                <label>Delivery Address</label>
                <p>{order.customerAddress}</p>
              </div>
            </div>
            <div className="info-item">
              <FaPhone className="info-icon" />
              <div>
                <label>Phone Number</label>
                <p>{order.customerPhone}</p>
              </div>
            </div>
            <div className="info-item">
              <FaTruck className="info-icon" />
              <div>
                <label>Payment Method</label>
                <p>{order.paymentType}</p>
              </div>
            </div>
          </div>
        </div>

        {/* Order Timeline for active orders */}
        {(order.orderStatus === 'PLACED' || order.orderStatus === 'PACKED' || order.orderStatus === 'SHIPPED') && (
          <div className="order-timeline">
            <h2>Order Timeline</h2>
            <div className="timeline">
              <div className={`timeline-item ${order.orderStatus === 'PLACED' || order.orderStatus === 'PACKED' || order.orderStatus === 'SHIPPED' ? 'completed' : ''}`}>
                <div className="timeline-marker">
                  <FaClock />
                </div>
                <div className="timeline-content">
                  <h4>Order Placed</h4>
                  <p>Your order has been confirmed</p>
                </div>
              </div>
              <div className={`timeline-item ${order.orderStatus === 'PACKED' || order.orderStatus === 'SHIPPED' ? 'completed' : ''}`}>
                <div className="timeline-marker">
                  <FaBoxOpen />
                </div>
                <div className="timeline-content">
                  <h4>Order Packed</h4>
                  <p>Your items have been packed</p>
                </div>
              </div>
              <div className={`timeline-item ${order.orderStatus === 'SHIPPED' ? 'completed' : ''}`}>
                <div className="timeline-marker">
                  <FaTruck />
                </div>
                <div className="timeline-content">
                  <h4>Order Shipped</h4>
                  <p>Your order is on the way</p>
                </div>
              </div>
              <div className={`timeline-item ${(order.orderStatus as string) === 'DELIVERED' ? 'completed' : ''}`}>
                <div className="timeline-marker">
                  <FaCheckCircle />
                </div>
                <div className="timeline-content">
                  <h4>Delivered</h4>
                  <p>Order delivered successfully</p>
                </div>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default OrderDetails;
