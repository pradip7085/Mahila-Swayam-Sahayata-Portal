import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { CartProvider } from './context/CartContext';
import { LanguageProvider } from './context/LanguageContext';
import MainLayout from './layouts/MainLayout';
import ProtectedRoute from './routes/ProtectedRoute';

import HomePage from './pages/HomePage';
import AboutUsPage from './pages/AboutUsPage';
import ProductsPage from './pages/ProductsPage';
import ProductDetailsPage from './pages/ProductDetailsPage';
import ShgDirectoryPage from './pages/ShgDirectoryPage';
import HowItWorksPage from './pages/HowItWorksPage';
import ContactUsPage from './pages/ContactUsPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import RegisterShgPage from './pages/RegisterShgPage';

import CustomerDashboardPage from './pages/customer/CustomerDashboardPage';
import CustomerProfilePage from './pages/customer/CustomerProfilePage';
import CartPage from './pages/customer/CartPage';
import CheckoutPage from './pages/customer/CheckoutPage';
import CustomerOrdersPage from './pages/customer/CustomerOrdersPage';
import OrderTrackingPage from './pages/customer/OrderTrackingPage';

import ShgDashboardPage from './pages/shg/ShgDashboardPage';
import ShgProfilePage from './pages/shg/ShgProfilePage';
import ShgMembersPage from './pages/shg/ShgMembersPage';
import ShgAddProductPage from './pages/shg/ShgAddProductPage';
import ShgProductsPage from './pages/shg/ShgProductsPage';
import ShgOrdersPage from './pages/shg/ShgOrdersPage';
import ShgReportsPage from './pages/shg/ShgReportsPage';

import AdminDashboardPage from './pages/admin/AdminDashboardPage';
import AdminUsersPage from './pages/admin/AdminUsersPage';
import AdminShgsPage from './pages/admin/AdminShgsPage';
import AdminProductsPage from './pages/admin/AdminProductsPage';
import AdminCategoriesPage from './pages/admin/AdminCategoriesPage';
import AdminOrdersPage from './pages/admin/AdminOrdersPage';
import AdminReportsPage from './pages/admin/AdminReportsPage';

export function AppRoutes() {
  return (
    <MainLayout>
      <Routes>
        {/* Public Pages */}
        <Route path="/" element={<HomePage />} />
        <Route path="/about" element={<AboutUsPage />} />
        <Route path="/products" element={<ProductsPage />} />
        <Route path="/products/:id" element={<ProductDetailsPage />} />
        <Route path="/shg-directory" element={<ShgDirectoryPage />} />
        <Route path="/how-it-works" element={<HowItWorksPage />} />
        <Route path="/contact" element={<ContactUsPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/register-shg" element={<RegisterShgPage />} />

        {/* Customer Pages */}
        <Route
          path="/cart"
          element={
            <ProtectedRoute allowedRoles={['CUSTOMER', 'SHG']}>
              <CartPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/checkout"
          element={
            <ProtectedRoute allowedRoles={['CUSTOMER', 'SHG']}>
              <CheckoutPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/customer/dashboard"
          element={
            <ProtectedRoute allowedRoles={['CUSTOMER']}>
              <CustomerDashboardPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/customer/profile"
          element={
            <ProtectedRoute allowedRoles={['CUSTOMER']}>
              <CustomerProfilePage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/customer/orders"
          element={
            <ProtectedRoute allowedRoles={['CUSTOMER', 'SHG']}>
              <CustomerOrdersPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/customer/orders/:id"
          element={
            <ProtectedRoute allowedRoles={['CUSTOMER', 'SHG']}>
              <OrderTrackingPage />
            </ProtectedRoute>
          }
        />

        {/* SHG Pages */}
        <Route
          path="/shg/dashboard"
          element={
            <ProtectedRoute allowedRoles={['SHG']}>
              <ShgDashboardPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/shg/profile"
          element={
            <ProtectedRoute allowedRoles={['SHG']}>
              <ShgProfilePage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/shg/members"
          element={
            <ProtectedRoute allowedRoles={['SHG']}>
              <ShgMembersPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/shg/add-product"
          element={
            <ProtectedRoute allowedRoles={['SHG']}>
              <ShgAddProductPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/shg/products"
          element={
            <ProtectedRoute allowedRoles={['SHG']}>
              <ShgProductsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/shg/orders"
          element={
            <ProtectedRoute allowedRoles={['SHG']}>
              <ShgOrdersPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/shg/reports"
          element={
            <ProtectedRoute allowedRoles={['SHG']}>
              <ShgReportsPage />
            </ProtectedRoute>
          }
        />

        {/* Admin Pages */}
        <Route
          path="/admin/dashboard"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AdminDashboardPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/users"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AdminUsersPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/shgs"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AdminShgsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/products"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AdminProductsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/categories"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AdminCategoriesPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/orders"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AdminOrdersPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/reports"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AdminReportsPage />
            </ProtectedRoute>
          }
        />
      </Routes>
    </MainLayout>
  );
}

export default function App() {
  return (
    <LanguageProvider>
      <AuthProvider>
        <CartProvider>
          <BrowserRouter>
            <AppRoutes />
          </BrowserRouter>
        </CartProvider>
      </AuthProvider>
    </LanguageProvider>
  );
}
