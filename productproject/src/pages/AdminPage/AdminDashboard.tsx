import { useState, useEffect } from 'react';
import type { Order } from '../../types/type';
import { useProducts } from '../../hooks/useProducts';
import { getAllOrders } from '../../api/orderApi';
import {
  FaShoppingCart, FaBox, FaClock, FaCheckCircle,
  FaRupeeSign, FaClipboardList
} from "react-icons/fa";
import { useNavigate } from 'react-router';

// Admin Dashboard Component
const AdminDashboard = () => {
  const navigate = useNavigate();
  const [orders, setOrders] = useState<Order[]>([]);
  const { data } = useProducts('', 'All');
  const { totalElements } = data || { totalElements: 0 };

  // Fetch orders
  const fetchOrders = async () => {
    try {
      const response = await getAllOrders();
      setOrders(response);
    } catch (e: any) {
      console.error('Fetch orders failed:', e?.response?.data?.message || '');
    }
  };

  useEffect(() => {
    fetchOrders();
  }, []);

  // Get status info with icon and color
  const getStatusInfo = (status: string) => {
    switch (status) {
      case 'PLACED':
        return { color: '#007bff', icon: <FaShoppingCart />, bgColor: '#e7f3ff', text: 'Order Placed' };
      case 'PACKED':
        return { color: '#ffc107', icon: <FaBox />, bgColor: '#fff8e1', text: 'Order Packed' };
      case 'SHIPPED':
        return { color: '#17a2b8', icon: <FaShoppingCart />, bgColor: '#e0f7fa', text: 'Order Shipped' };
      case 'DELIVERED':
        return { color: '#28a745', icon: <FaCheckCircle />, bgColor: '#e8f5e8', text: 'Delivered' };
      case 'CANCELLED':
        return { color: '#dc3545', icon: <FaClipboardList />, bgColor: '#fceaea', text: 'Cancelled' };
      default:
        return { color: '#6c757d', icon: <FaClipboardList />, bgColor: '#f8f9fa', text: status };
    }
  };

  // Calculate dashboard metrics
  const totalOrders = orders.length;
//   const totalProducts = content.length;
  const pendingOrders = orders.filter(o => o.orderStatus === 'PLACED').length;
  const completedOrders = orders.filter(o => o.orderStatus === 'DELIVERED').length;
  const totalRevenue = orders
    .filter(o => o.orderStatus === 'DELIVERED')
    .reduce((sum, order) => sum + order.totalPrice, 0);

  return (
    <div className='dashboard-view'>
      <div className='dashboard-header'>
        <h2>Overview</h2>
      </div>

      {/* Metrics Cards */}
      <div className='metrics-grid'>
        <div className='metric-card total-orders' onClick={() => navigate('/admin/orders')}>
          <div className='metric-icon'>
            <FaShoppingCart />
          </div>
          <div className='metric-content'>
            <h3>{totalOrders}</h3>
            <p>Total Orders</p>
          </div>
        </div>

        <div className='metric-card total-products' onClick={() => navigate('/admin/products')}>
          <div className='metric-icon'>
            <FaBox />
          </div>
          <div className='metric-content'>
            <h3>{totalElements}</h3>
            <p>Total Products</p>
          </div>
        </div>

        <div className='metric-card pending-orders'>
          <div className='metric-icon'>
            <FaClock />
          </div>
          <div className='metric-content'>
            <h3>{pendingOrders}</h3>
            <p>Pending Orders</p>
          </div>
        </div>

        <div className='metric-card completed-orders'>
          <div className='metric-icon'>
            <FaCheckCircle />
          </div>
          <div className='metric-content'>
            <h3>{completedOrders}</h3>
            <p>Completed Orders</p>
          </div>
        </div>

        <div className='metric-card total-revenue'>
          <div className='metric-icon'>
            <FaRupeeSign />
          </div>
          <div className='metric-content'>
            <h3>₹{totalRevenue.toFixed(2)}</h3>
            <p>Total Revenue</p>
          </div>
        </div>
      </div>

      {/* Recent Orders */}
      <div className='recent-orders-section'>
        <h3>Recent Orders</h3>
        <div className='recent-orders-list'>
          {orders.slice(0, 5).map((order) => {
            const statusInfo = getStatusInfo(order.orderStatus);
            return (
              <div key={order.orderId} className='recent-order-card' onClick={() => navigate(`/orders/${order.orderId}`)}>
                <div className='order-info'>
                  <span className='order-id'>#{order.orderId}</span>
                  <span className='order-customer'>{order.customerName}</span>
                </div>
                <div className='order-status' style={{ backgroundColor: statusInfo.bgColor, color: statusInfo.color }}>
                  {statusInfo.icon}
                  <span>{statusInfo.text}</span>
                </div>
                <div className='order-amount'>₹{order.totalPrice.toFixed(2)}</div>
              </div>
            );
          })}
          {orders.length === 0 && (
            <div className='empty-state'>
              <FaClipboardList className='empty-icon' />
              <p>No orders yet</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
