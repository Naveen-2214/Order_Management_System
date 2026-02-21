export interface Agent {
    deliveryBoyId: string;
    name: string;
    email: string;
    phoneNumber: string;
    address: string;
    password: string;
    active: boolean;
}

export interface CartItems {
  imageUrl: string | undefined;
  productId: string;
  title: string;
  price: number;
  quantity: number;
}

export interface Cart {
  customerId: string;
  items: CartItems[];
  totalPrice: number;
}

export type OrderStatus = 'PLACED' | 'PACKED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED' | 'RETURNED';

export interface OrderItem {
  productId: string;
  title: string;
  price: number;
  quantity: number;
  imageUrl: string;
}

export interface Order {
  orderId: string;
  customerName: string;
  items?: Array<OrderItem>;
  customerAddress: string;
  customerPhone: string;
  totalPrice: number;
  orderStatus: OrderStatus;
  paymentType: PaymentType;
  deliveryBoyId: string | null;
  deliveredAt?: string; // ISO datetime string
}

export interface OrderDetails {
  orderId: string;
  customerName: string;
  totalPrice: number;
  orderStatus: OrderStatus;
}

export interface Product {
  productId: string;
  title: string;
  description: string;
  price: number;
  category: string;
  imageUrl: string;
  rating: number;
  quantity: number;
}

export interface CreateProduct {
  title: string;
  description: string;
  price: number;
  category: string;
  imageUrl: string;
  rating: number;
  quantity: number;
}

export type OrderStatusFilter = 'ALL' | 'PLACED' | 'PACKED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED' | 'RETURNED';

export type PendingOrders = 'ALL' | 'PENDING';

export type LoginRole = 'customer' | 'delivery' | 'admin';


export interface CustomerData {
  address: string;
  customerId: string;
  email: string;
  name: string;
  password: string;
  phoneNumber: string;
  role: string;
}

export interface AgentData {
  deliveryBoyId: string;
  email: string;
  name: string;
  password: string;
  phoneNumber: string;
  active: boolean;
  address: string;
  role: string;
}

export interface AdminData {
  id: string;
  adminId: string;
  name: string;
  email: string;
  phoneNumber: string;
  address: string;
  role: string;
}

export interface updateProfilePayload {
  name?: string;
  email?: string;
  phoneNumber?: string;
  address?: string;
  password?: string;
  role?: string;
}

export interface CartRequest {
  productId: string;
  quantity: number;
}

export type PaymentType = 'COD' | 'CARD' | 'UPI';
