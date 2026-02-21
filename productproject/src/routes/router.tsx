import { createBrowserRouter } from "react-router";
import App from "../App";
import ProductsPage from "../pages/ProductsPage/ProductsPage";
import CartPage from "../pages/CartPage/CartPage";
import OrdersPage from "../pages/OrdersPage/OrdersPage";
import OrderDetails from "../pages/OrderDetailsPage/OrderDetails";
import AdminPage from "../pages/AdminPage/AdminPage";
import AdminDashboard from "../pages/AdminPage/AdminDashboard";
import AdminProducts from "../pages/AdminPage/AdminProducts";
import AdminOrders from "../pages/AdminPage/AdminOrders";
import DeliveryAgentPage from "../pages/DeliveryAgentPage/DeliveryAgentPage";
import { ProtectedRoute, Login, Register } from "../components/ProtectedRoute";
import ProfilePage from "../pages/ProfilePage/ProfilePage";
import ProductDetails from "../pages/ProductDetailsPage/ProductDetailsPage";

export const router = createBrowserRouter([
  {
    path: "/",
    element: <App />,
    children: [
      {
        index: true,
        element: <Login />
      },
      {
        path: 'register',
        element: <Register />
      },
      {
        path: 'home',
        element: (
          <ProtectedRoute allowedRoles={["CUSTOMER", "ADMIN"]}>
            <ProductsPage />
          </ProtectedRoute>
        )
      },
      {
        path: 'product/:id',
        element: (
          <ProtectedRoute allowedRoles={["CUSTOMER", "ADMIN"]}>
            <ProductDetails />
          </ProtectedRoute>
        )
      },
      {
        path: 'cart',
        element: (
          <ProtectedRoute allowedRoles={["CUSTOMER"]}>
            <CartPage />
          </ProtectedRoute>
        )
      },
      {
        path: 'orders',
        element: (
          <ProtectedRoute allowedRoles={["CUSTOMER", "ADMIN", "DELIVERY_AGENT"]}>
            <OrdersPage />
          </ProtectedRoute>
        )
      }
      , {
        path: 'orders/:orderId',
        element: (
          <ProtectedRoute allowedRoles={["CUSTOMER", "ADMIN", "DELIVERY_AGENT"]}>
            <OrderDetails />
          </ProtectedRoute>
        )
      },
      {
        path: 'admin',
        element: (
          <ProtectedRoute allowedRoles={["ADMIN"]}>
            <AdminPage />
          </ProtectedRoute>
        ),
        children: [
          {
            index: true,
            element: <AdminDashboard />
          },
          {
            path: 'products',
            element: <AdminProducts />
          },
          {
            path: 'orders',
            element: <AdminOrders />
          }
        ]
      },
      {
        path: 'agent',
        element: (
          <ProtectedRoute allowedRoles={["DELIVERY_AGENT"]}>
            <DeliveryAgentPage />
          </ProtectedRoute>
        )
      },
      {
        path: "profile",
        element: (
          <ProtectedRoute allowedRoles={["CUSTOMER", "DELIVERY_AGENT"]}>
            <ProfilePage />
          </ProtectedRoute>
        )
      }
    ]
  }
])

