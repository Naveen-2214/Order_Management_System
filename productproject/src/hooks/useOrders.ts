import { useEffect, useState, useCallback } from "react";
import { getOrders } from "../api/orderApi";
import type { Order } from "../types/type";
import { cancelOrders, returnOrders } from "../api/orderApi";

// Custom hook to manage orders for a customer
export const useOrders = (customerId: string) => {
	const [data, setData] = useState<Order[] | null>(null);
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState<any>(null);

	// Function to load orders
	const load = useCallback(async () => {
		setLoading(true);
		setError(null);
		console.log("Fetching orders for customerId:", customerId);
		const orders = await getOrders(customerId);
		if (orders) {
			console.log("Fetched orders:", orders);
			setData(orders);
		} else {
			console.log("Failed to fetch orders");
			setError("Failed to fetch orders");
		}
		setLoading(false);
	}, [customerId]);

	// Function to cancel an order
	const cancelOrder = async (orderId: string) => {
		const order = await cancelOrders(orderId);
		console.log("Cancelled order:", order);
		alert("Order Cancelled Successfully");
		load();
	};

	// Function to return an order
	const returnOrder = async (orderId: string) => {
		const order = await returnOrders(orderId);
		console.log("Returned order:", order);
		alert("Order Returned Successfully");
		load();
	};

	// Load orders on hook initialization or when customerId changes
	useEffect(() => {
		load();
	}, [load]);

	return { data, loading, error, cancelOrder, returnOrder, reload: load };
};

