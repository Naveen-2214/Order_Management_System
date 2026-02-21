import { useState, useEffect } from 'react';
import './DeliveryAgentPage.css'
import { deliverOrder, fetchAssignedOrders, shipOrders, updateAgentStatus } from '../../api/agentApi';
import type { Order, PendingOrders } from '../../types/type';

// Function to get agent details from local storage
const getAgent = () => {
  const agent = localStorage.getItem("user");
  if (agent) {
    const userObj = JSON.parse(agent);
    return userObj;
  }
}

// Delivery Agent Page Component
const DeliveryAgentPage = () => {
  const deliveryBoy = getAgent();
  const [active, setActive] = useState(deliveryBoy.active);
  const [assigned, setAssigned] = useState<Order[]>([]);
  const [pending, setPending] = useState<PendingOrders>('ALL');

  // Toggle agent active status
  const toggleActive = async () => {
    const agentId = deliveryBoy.deliveryBoyId;
    try {
      const res = await updateAgentStatus(agentId);
      alert(res.message);
      setActive(!active);
    } catch (e: any) {
      alert(e.response.data.message);
    }
  };

  // Fetch assigned orders
  const fetchAssigned = async () => {
    try {
      const res = await fetchAssignedOrders(deliveryBoy.deliveryBoyId);
      if (pending === 'PENDING') {
        const filtered = (res as Order[]).filter((order) => (order.orderStatus === 'DELIVERED' || order.orderStatus === 'CANCELLED' || order.orderStatus === 'RETURNED') ? false : order);
        setAssigned(filtered || []);
        return;
      } else if (pending === 'ALL') {
        setAssigned(res || []);
      }
    } catch (e: any) {
      if (e.status === 404) {
        setAssigned([]);
        return;
      }
      alert(e.response.data.message);
    }
  };

  // Fetch assigned orders when active status or pending filter changes
  useEffect(() => { fetchAssigned(); }, [active, pending]);

  // Handle order delivery or shipping
  const deliveredOrder = async (orderId: string, orderStatus: string) => {
    try {
      if (orderStatus === 'PACKED') {
        await shipOrders(orderId);
        fetchAssigned();
        alert("updated");
        return;
      } else if (orderStatus === 'SHIPPED') {
        await deliverOrder(orderId);
        fetchAssigned();
        alert("updated");
        return;
      }
    } catch (e: any) {
      alert(e.response.data.message);
    }
  }

  return (
    <div className='delivery-agent-page-container'>
      <div className='agent-name-active-btn-container'>
        <h2>Welcome {deliveryBoy.name}</h2>
        <button className={active ? 'go-offline-btn' : 'go-active-btn'} onClick={toggleActive}>{active ? 'Go Offline' : 'Go Active'}</button>
      </div>
      <section className='agent-assigned-deliveries-container'>
        <div className='header-container'>
          <h3>Assigned Deliveries</h3>
          <div className='filter-buttons'>
            <button className={pending === 'ALL' ? 'active-btn' : 'filter-btn'} onClick={() => setPending('ALL')}>All</button>
            <button className={pending === 'PENDING' ? 'active-btn' : 'filter-btn'} onClick={() => setPending('PENDING')}>Pending</button>
          </div>
        </div>
        <ul className='agent-orders-list-container'>
          {assigned.length === 0 ? (
            <div className='no-orders-message'>
              <div className='no-orders-icon'>📦</div>
              <h4>No deliveries assigned</h4>
              <p>You don't have any deliveries assigned at the moment. Check back later or go online to receive new orders.</p>
            </div>
          ) : (
            assigned.map(a => (
              <li key={a.orderId} className='agent-order-list-item'>
                <div className='order-info'>
                  <div className='order-header'>
                    <div className='order-id-status'>
                      <h4 className='order-id'>Order #{a.orderId}</h4>
                      <span className={`order-status status-${a.orderStatus.toLowerCase()}`}>
                        {a.orderStatus}
                      </span>
                    </div>
                  </div>
                  <div className='customer-details'>
                    <div className='customer-info'>
                      <div className='info-item'>
                        <span className='info-label'>Customer:</span>
                        <span className='info-value'>{a.customerName}</span>
                      </div>
                      <div className='info-item'>
                        <span className='info-label'>Phone:</span>
                        <span className='info-value'>{a.customerPhone}</span>
                      </div>
                    </div>
                    <div className='address-info'>
                      <span className='info-label'>Delivery Address:</span>
                      <span className='info-value address'>{a.customerAddress}</span>
                    </div>
                  </div>
                </div>
                <div className='order-actions'>
                  {a.orderStatus === 'PACKED' && (
                    <button className='action-btn ship-btn' onClick={() => deliveredOrder(a.orderId, a.orderStatus)}>
                      🚚 Ship Order
                    </button>
                  )}
                  {a.orderStatus === 'SHIPPED' && (
                    <button className='action-btn deliver-btn' onClick={() => deliveredOrder(a.orderId, a.orderStatus)}>
                      ✅ Mark Delivered
                    </button>
                  )}
                  {(a.orderStatus !== 'PACKED' && a.orderStatus !== 'SHIPPED') && (
                    <div className='status-message'>
                      <span className='status-text'>Order {a.orderStatus.charAt(0) + a.orderStatus.slice(1).toLowerCase()}</span>
                    </div>
                  )}
                </div>
              </li>
            ))
          )}
        </ul>
      </section>
    </div>
  );
};

export default DeliveryAgentPage;
