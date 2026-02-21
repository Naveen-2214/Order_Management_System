import { useState, useEffect } from 'react';
import type { Order, Agent, OrderStatusFilter } from '../../types/type';
import { assignAgentToOrder, getAllOrders, packOrders } from '../../api/orderApi';
import { fetchActiveAgetns } from '../../api/agentApi';
import { NavLink } from 'react-router';
import {
  FaShoppingCart, FaBox, FaTruck, FaCheckCircle, FaTimesCircle,
  FaClipboardList, FaUserCog, FaUser, FaMapMarkerAlt, FaPhone,
  FaCalendarAlt, FaEye, FaSpinner
} from "react-icons/fa";

// Admin Orders Component
const AdminOrders = () => {
  const [orders, setOrders] = useState<Order[]>([]);
  const [agents, setAgents] = useState<Agent[]>([]);
  const [assignMap, setAssignMap] = useState<Record<string, string>>({});
  const [orderFilterByStatus, setOrderFilterByStatus] = useState<OrderStatusFilter>('ALL');
  const [filteredOrders, setFilteredOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(false);

  // Fetch orders
  const fetchOrders = async () => {
    setLoading(true);
    try {
      const response = await getAllOrders();
      setOrders(response);
    } catch (e: any) {
      console.error('Fetch orders failed:', e?.response?.data?.message || '');
    } finally {
      setLoading(false);
    }
  };

  // Fetch agents
  const fetchAgents = async () => {
    try {
      const response = await fetchActiveAgetns();
      setAgents(response);
    } catch (e: any) {
      console.error('Fetch agents failed:', e?.response?.data?.message || '');
    }
  };

  // Filter orders based on selected status
  useEffect(() => {
    if (orderFilterByStatus === 'ALL') {
      setFilteredOrders(orders);
    } else {
      const filtered = orders.filter(o => o.orderStatus === orderFilterByStatus);
      setFilteredOrders(filtered);
    }
  }, [orderFilterByStatus, orders]);

  // Change order status
  const changeStatus = async (orderId: string) => {
    setLoading(true);
    try {
      await packOrders(orderId);
      fetchOrders();
      alert('Order status updated!');
    } catch (e: any) {
      alert('Status update failed: ' + (e?.response?.data?.message || ''));
    } finally {
      setLoading(false);
    }
  };

  // Assign an order to a delivery agent
  const assignToAgent = async (orderId: string) => {
    const agentId = assignMap[orderId];
    if (!agentId) return alert('Please select an agent first');
    setLoading(true);
    try {
      const res = await assignAgentToOrder(orderId, agentId);
      if (!res) throw new Error('Assign failed');
      if (res.orderStatus === 'PACKED') {
        fetchOrders();
        setAgents(await fetchActiveAgetns());
        alert('Order assigned to agent successfully!');
        return;
      }
      fetchOrders();
      alert('Order assigned successfully!');
    } catch (e: any) {
      alert('Assign failed: ' + (e?.response?.data?.message || ''));
    } finally {
      setLoading(false);
    }
  };

  // Get status info with icon and color
  const getStatusInfo = (status: string) => {
    switch (status) {
      case 'PLACED':
        return { color: '#007bff', icon: <FaShoppingCart />, bgColor: '#e7f3ff', text: 'Order Placed' };
      case 'PACKED':
        return { color: '#ffc107', icon: <FaBox />, bgColor: '#fff8e1', text: 'Order Packed' };
      case 'SHIPPED':
        return { color: '#17a2b8', icon: <FaTruck />, bgColor: '#e0f7fa', text: 'Order Shipped' };
      case 'DELIVERED':
        return { color: '#28a745', icon: <FaCheckCircle />, bgColor: '#e8f5e8', text: 'Delivered' };
      case 'CANCELLED':
        return { color: '#dc3545', icon: <FaTimesCircle />, bgColor: '#fceaea', text: 'Cancelled' };
      default:
        return { color: '#6c757d', icon: <FaClipboardList />, bgColor: '#f8f9fa', text: status };
    }
  };

  useEffect(() => { fetchOrders(); fetchAgents(); }, []);

  return (
    <div className='orders-view'>
      <div className='view-header'>
        <h2>Order Management</h2>
      </div>

      {loading && (
        <div className='loading-overlay'>
          <div className='loading-spinner'>
            <FaSpinner className='spinner-icon' />
            <p>Loading...</p>
          </div>
        </div>
      )}

      {/* Status Filters */}
      <div className='status-filters'>
        <button
          className={`status-filter ${orderFilterByStatus === 'ALL' ? 'active' : ''}`}
          onClick={() => setOrderFilterByStatus('ALL')}
        >
          All Orders ({orders.length})
        </button>
        <button
          className={`status-filter ${orderFilterByStatus === 'PLACED' ? 'active' : ''}`}
          onClick={() => setOrderFilterByStatus('PLACED')}
        >
          <FaShoppingCart /> Placed ({orders.filter(o => o.orderStatus === 'PLACED').length})
        </button>
        <button
          className={`status-filter ${orderFilterByStatus === 'PACKED' ? 'active' : ''}`}
          onClick={() => setOrderFilterByStatus('PACKED')}
        >
          <FaBox /> Packed ({orders.filter(o => o.orderStatus === 'PACKED').length})
        </button>
        <button
          className={`status-filter ${orderFilterByStatus === 'SHIPPED' ? 'active' : ''}`}
          onClick={() => setOrderFilterByStatus('SHIPPED')}
        >
          <FaTruck /> Shipped ({orders.filter(o => o.orderStatus === 'SHIPPED').length})
        </button>
        <button
          className={`status-filter ${orderFilterByStatus === 'DELIVERED' ? 'active' : ''}`}
          onClick={() => setOrderFilterByStatus('DELIVERED')}
        >
          <FaCheckCircle /> Delivered ({orders.filter(o => o.orderStatus === 'DELIVERED').length})
        </button>
        <button
          className={`status-filter ${orderFilterByStatus === 'CANCELLED' ? 'active' : ''}`}
          onClick={() => setOrderFilterByStatus('CANCELLED')}
        >
          <FaTimesCircle /> Cancelled ({orders.filter(o => o.orderStatus === 'CANCELLED').length})
        </button>
        <button
          className={`status-filter ${orderFilterByStatus === 'RETURNED' ? 'active' : ''}`}
          onClick={() => setOrderFilterByStatus('RETURNED')}
        >
          <FaClipboardList /> Returned ({orders.filter(o => o.orderStatus === 'RETURNED').length})
        </button>
      </div>

      {/* Orders Grid */}
      <div className='orders-grid'>
        {filteredOrders.length === 0 ? (
          <div className='empty-state'>
            <FaClipboardList className='empty-icon' />
            <p>No orders found for this status</p>
          </div>
        ) : (
          filteredOrders.map((item: Order) => {
            const statusInfo = getStatusInfo(item.orderStatus);
            return (
              <div key={item.orderId} className='order-card'>
                <div className='order-header'>
                  <div className='order-id'>#{item.orderId}</div>
                  <div className='order-status-badge' style={{ backgroundColor: statusInfo.bgColor, color: statusInfo.color }}>
                    {statusInfo.icon}
                    <span>{statusInfo.text}</span>
                  </div>
                </div>

                <div className='order-details'>
                  <div className='order-info'>
                    <div className='info-item'>
                      <FaUser className='info-icon' />
                      <span>{item.customerName}</span>
                    </div>
                    <div className='info-item'>
                      <FaMapMarkerAlt className='info-icon' />
                      <span>{item.customerAddress}</span>
                    </div>
                    <div className='info-item'>
                      <FaPhone className='info-icon' />
                      <span>{item.customerPhone}</span>
                    </div>
                    <div className='info-item'>
                      <FaCalendarAlt className='info-icon' />
                      <span>{new Date().toLocaleDateString()}</span>
                    </div>
                  </div>

                  <div className='order-amount'>
                    <span className='amount-label'>Total:</span>
                    <span className='amount-value'>₹{item.totalPrice.toFixed(2)}</span>
                  </div>
                </div>

                <div className='order-actions'>
                  {item.orderStatus === 'PLACED' && (
                    <button className='action-btn pack-btn' onClick={() => changeStatus(item.orderId)}>
                      <FaBox /> Pack Order
                    </button>
                  )}

                  {item.orderStatus === 'PACKED' && !item.deliveryBoyId && (
                    <div className='assign-section'>
                      <select
                        value={assignMap[item.orderId] || ''}
                        onChange={e => setAssignMap(prev => ({ ...prev, [item.orderId]: e.target.value }))}
                        className='agent-select'
                      >
                        <option value="">Select Agent</option>
                        {agents.map((a: Agent) => (
                          <option key={a.deliveryBoyId} value={a.deliveryBoyId}>
                            {a.name}
                          </option>
                        ))}
                      </select>
                      <button
                        className='action-btn assign-btn'
                        onClick={() => assignToAgent(item.orderId)}
                        disabled={!assignMap[item.orderId]}
                      >
                        <FaUserCog /> Assign
                      </button>
                    </div>
                  )}

                  {item.deliveryBoyId && (
                    <div className='assigned-agent'>
                      <FaUserCog className='agent-icon' />
                      <span>Assigned to: {item.deliveryBoyId}</span>
                    </div>
                  )}

                  <NavLink to={`/orders/${item.orderId}`} className='action-btn details-btn'>
                    <FaEye /> View Details
                  </NavLink>
                </div>
              </div>
            );
          })
        )}
      </div>
    </div>
  );
};

export default AdminOrders;
