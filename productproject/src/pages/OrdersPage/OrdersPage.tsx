import './OrdersPage.css'
import { useOrders } from '../../hooks/useOrders';
import { NavLink } from 'react-router';
import { FaEye, FaTimes, FaUndo, FaShoppingBag, FaCalendarAlt, FaRupeeSign, FaCheckCircle, FaClock, FaTruck, FaBoxOpen } from 'react-icons/fa';
import type { OrderDetails } from '../../types/type';

// Function to get user ID from local storage
const getUserId = () => {
  const user = localStorage.getItem("user");
  if (user) {
    const userObj = JSON.parse(user);
    return userObj.customerId;
  }
}

// Check if return button should be shown (within 7 days of delivery)
const isReturnButtonVisible = (deliveredAt: string | undefined): boolean => {
  if (!deliveredAt) return false;
  
  const deliveryTime = new Date(deliveredAt).getTime();
  const currentTime = new Date().getTime();
  const sevenDaysInMs = 7 * 24 * 60 * 60 * 1000; // 7 days in milliseconds // 10 * 60 * 1000 for testing purpose only
  
  return (currentTime - deliveryTime) < sevenDaysInMs;
};

// Get status color and icon
const getStatusInfo = (status: string) => {
  switch (status) {
    case 'PLACED':
      return { color: '#007bff', icon: <FaClock />, text: 'Order Placed' };
    case 'PACKED':
      return { color: '#ffc107', icon: <FaBoxOpen />, text: 'Order Packed' };
    case 'SHIPPED':
      return { color: '#17a2b8', icon: <FaTruck />, text: 'Order Shipped' };
    case 'DELIVERED':
      return { color: '#28a745', icon: <FaCheckCircle />, text: 'Delivered' };
    case 'CANCELLED':
      return { color: '#dc3545', icon: <FaTimes />, text: 'Cancelled' };
    case 'RETURNED':
      return { color: '#6c757d', icon: <FaUndo />, text: 'Returned' };
    default:
      return { color: '#6c757d', icon: <FaShoppingBag />, text: status };
  }
};

// Orders Page Component
function OrdersPage() {
    const { data, cancelOrder, returnOrder } = useOrders(getUserId());

    return (
        <div className="orders-page">
            <div className="orders-container">
                <div className="orders-header">
                    <h1><FaShoppingBag /> My Orders</h1>
                    <p>Track and manage your order history</p>
                </div>

                {!data || data.length === 0 ? (
                    <div className="empty-orders">
                        <div className="empty-icon">
                            <FaShoppingBag size={64} />
                        </div>
                        <h2>No Orders Yet</h2>
                        <p>You haven't placed any orders yet. Start shopping to see your orders here!</p>
                        <NavLink to="/home" className="shop-now-btn">
                            <FaShoppingBag /> Start Shopping
                        </NavLink>
                    </div>
                ) : (
                    <div className="orders-list">
                        {data.map((order: OrderDetails) => {
                            const statusInfo = getStatusInfo(order.orderStatus);
                            return (
                                <div key={order.orderId} className="order-card">
                                    <div className="order-header">
                                        <div className="order-id">
                                            <span className="label">Order ID: </span>
                                            <span className="value">{order.orderId}</span>
                                        </div>
                                        <div className="order-status" style={{ color: statusInfo.color }}>
                                            {statusInfo.icon}
                                            <span>{statusInfo.text}</span>
                                        </div>
                                    </div>

                                    <div className="order-content">
                                        <div className="order-info">
                                            <div className="info-item">
                                                <FaRupeeSign className="info-icon" />
                                                <div>
                                                    <span className="label">Total Amount</span>
                                                    <span className="value">₹{order.totalPrice.toFixed(2)}</span>
                                                </div>
                                            </div>
                                            <div className="info-item">
                                                <FaCalendarAlt className="info-icon" />
                                                <div>
                                                    <span className="label">Order Date</span>
                                                    <span className="value">{new Date().toLocaleDateString()}</span>
                                                </div>
                                            </div>
                                        </div>

                                        <div className="order-actions">
                                            <NavLink to={`/orders/${order.orderId}`} className="action-btn details-btn">
                                                <FaEye /> View Details
                                            </NavLink>
                                            {order.orderStatus === 'PLACED' && (
                                                <button
                                                    className="action-btn cancel-btn"
                                                    onClick={() => cancelOrder(order.orderId)}
                                                >
                                                    <FaTimes /> Cancel Order
                                                </button>
                                            )}
                                            {order.orderStatus === 'DELIVERED' && isReturnButtonVisible((order as any).deliveredAt) && (
                                                <button
                                                    className="action-btn return-btn"
                                                    onClick={() => returnOrder(order.orderId)}
                                                >
                                                    <FaUndo /> Return Order
                                                </button>
                                            )}
                                        </div>
                                    </div>

                                    {/* Order Progress Bar for active orders */}
                                    {(order.orderStatus === 'PLACED' || order.orderStatus === 'PACKED' || order.orderStatus === 'SHIPPED' || order.orderStatus === 'DELIVERED') && (
                                        <div className="order-progress">
                                            <div className="progress-bar">
                                                <div
                                                    className="progress-fill"
                                                    style={{
                                                        width: order.orderStatus === 'PLACED' ? '33%' :
                                                               order.orderStatus === 'PACKED' ? '66%' :
                                                               (order.orderStatus === 'SHIPPED' || order.orderStatus === 'DELIVERED') ? '100%' : '0%'
                                                    }}
                                                ></div>
                                            </div>
                                            <div className="progress-steps">
                                                <span className={order.orderStatus === 'PLACED' || order.orderStatus === 'PACKED' || order.orderStatus === 'SHIPPED' || order.orderStatus === 'DELIVERED' ? 'active' : ''}>Ordered</span>
                                                <span className={order.orderStatus === 'PACKED' || order.orderStatus === 'SHIPPED' || order.orderStatus === 'DELIVERED' ? 'active' : ''}>Packed</span>
                                                <span className={order.orderStatus === 'SHIPPED' || order.orderStatus === 'DELIVERED' ? 'active' : ''}>Shipped</span>
                                                <span className={order.orderStatus === 'DELIVERED' ? 'active' : ''}>Delivered</span>
                                            </div>
                                        </div>
                                    )}
                                </div>
                            );
                        })}
                    </div>
                )}
            </div>
        </div>
    )
}

export default OrdersPage