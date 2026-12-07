import { describe, expect, it, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { AuthProvider } from '../context/AuthContext';
import { CartProvider } from '../context/CartContext';
import { LanguageProvider } from '../context/LanguageContext';
import { AppRoutes } from '../App';
import * as portalService from '../services/portalService';

vi.mock('../services/portalService', () => ({
  authService: {
    login: vi.fn(),
    registerCustomer: vi.fn(),
    registerShg: vi.fn(),
    logout: vi.fn().mockResolvedValue({}),
    forgotPassword: vi.fn(),
    resetPassword: vi.fn()
  },
  catalogService: {
    getProducts: vi.fn().mockResolvedValue({
      content: [
        {
          id: 1,
          name: 'Handwoven Bamboo Basket',
          nameMr: 'बांबूची टोपली',
          categoryNameEn: 'Handicrafts',
          categoryNameMr: 'हस्तकला वस्तू',
          shgGroupName: 'Savitribai SHG',
          shgDistrict: 'Satara',
          price: 650,
          discountPrice: 549,
          effectivePrice: 549,
          stockQuantity: 10,
          unit: 'Set',
          averageRating: 4.8,
          images: []
        }
      ],
      totalPages: 1
    }),
    getCategories: vi.fn().mockResolvedValue([
      { id: 1, nameEn: 'Handicrafts', nameMr: 'हस्तकला वस्तू', iconName: 'bi-palette' }
    ]),
    getShgDirectory: vi.fn().mockResolvedValue([]),
    getProductById: vi.fn().mockResolvedValue({
      id: 1,
      name: 'Handwoven Bamboo Basket',
      description: 'Eco-friendly bamboo basket set.',
      categoryNameEn: 'Handicrafts',
      categoryNameMr: 'हस्तकला वस्तू',
      shgGroupName: 'Savitribai SHG',
      shgVillage: 'Wai',
      shgDistrict: 'Satara',
      price: 650,
      discountPrice: 549,
      effectivePrice: 549,
      stockQuantity: 10,
      unit: 'Set',
      averageRating: 4.8,
      reviewCount: 2,
      images: []
    }),
    getReviews: vi.fn().mockResolvedValue([])
  },
  cartService: {
    getCart: vi.fn().mockResolvedValue({ items: [], totalItems: 0, subtotal: 0, estimatedDeliveryCharge: 0, estimatedTotal: 0 }),
    addItem: vi.fn(),
    updateQuantity: vi.fn(),
    removeItem: vi.fn(),
    clearCart: vi.fn()
  },
  orderService: {
    getMyOrders: vi.fn().mockResolvedValue([]),
    placeOrder: vi.fn()
  },
  customerService: {
    getProfile: vi.fn(),
    getAddresses: vi.fn().mockResolvedValue([])
  },
  shgService: {
    getDashboard: vi.fn().mockResolvedValue({
      shgGroupId: 1,
      groupName: 'Rajmata Jijau Hastakala Bachat Gat',
      verificationStatus: 'PENDING',
      totalMembers: 4,
      totalProducts: 0,
      approvedProducts: 0,
      pendingProducts: 0,
      totalOrders: 0,
      totalRevenue: 0,
      monthlyRevenue: 0,
      bestSellingProducts: []
    })
  },
  adminService: {
    getDashboard: vi.fn().mockResolvedValue({
      totalUsers: 12,
      totalCustomers: 8,
      totalShgs: 3,
      pendingShgApprovals: 1,
      verifiedShgs: 2,
      totalProducts: 10,
      pendingProductApprovals: 2,
      totalOrders: 5,
      deliveredOrders: 3,
      totalSales: 4250,
      monthlyRevenue: 1850
    })
  },
  notificationService: {
    getNotifications: vi.fn().mockResolvedValue([])
  }
}));

function renderAt(route = '/') {
  return render(
    <LanguageProvider>
      <AuthProvider>
        <CartProvider>
          <MemoryRouter initialEntries={[route]}>
            <AppRoutes />
          </MemoryRouter>
        </CartProvider>
      </AuthProvider>
    </LanguageProvider>
  );
}

describe('Mahila Swayam Sahayata Portal Frontend', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  it('renders Home page and switches between English and Marathi', async () => {
    renderAt('/');
    expect(await screen.findByText(/Authentic Handmade Products by Mahila Bachat Gat/i)).toBeInTheDocument();
    expect(await screen.findByText('Handwoven Bamboo Basket')).toBeInTheDocument();

    fireEvent.click(screen.getByText('मराठी'));
    expect(await screen.findByText(/महिला बचत गटांची अस्सल हस्तनिर्मित उत्पादने/i)).toBeInTheDocument();
  });

  it('logs in a customer and navigates to customer dashboard', async () => {
    portalService.authService.login.mockResolvedValueOnce({
      token: 'mock-jwt',
      userId: 5,
      fullName: 'Priya Kulkarni',
      email: 'priya@mahilaportal.in',
      phone: '9823007788',
      role: 'CUSTOMER',
      preferredLanguage: 'en'
    });

    renderAt('/login');
    fireEvent.change(screen.getByPlaceholderText('name@example.com'), {
      target: { value: 'priya@mahilaportal.in' }
    });
    fireEvent.change(screen.getByPlaceholderText('••••••••'), {
      target: { value: 'Password@123' }
    });
    fireEvent.click(screen.getByRole('button', { name: /Login/i }));

    await waitFor(() => {
      expect(screen.getByText(/Customer Dashboard/i)).toBeInTheDocument();
    });
  });

  it('registers a customer through the registration form', async () => {
    portalService.authService.registerCustomer.mockResolvedValueOnce({
      token: 'new-jwt',
      userId: 99,
      fullName: 'Asha Pawar',
      email: 'asha@mahilaportal.in',
      phone: '9876543210',
      role: 'CUSTOMER',
      preferredLanguage: 'en'
    });

    renderAt('/register');
    const inputs = document.querySelectorAll('form input');
    fireEvent.change(inputs[0], { target: { value: 'Asha Pawar' } });
    fireEvent.change(inputs[1], { target: { value: 'asha@mahilaportal.in' } });
    fireEvent.change(inputs[2], { target: { value: '9876543210' } });
    fireEvent.change(inputs[3], { target: { value: 'Password@123' } });
    fireEvent.click(screen.getByRole('button', { name: /Register/i }));

    await waitFor(() => {
      expect(portalService.authService.registerCustomer).toHaveBeenCalled();
      expect(screen.getByText(/Customer Dashboard/i)).toBeInTheDocument();
    });
  });

  it('renders Cart items and proceeds to Checkout workflow', async () => {
    localStorage.setItem('mssp_token', 'mock-jwt');
    localStorage.setItem(
      'mssp_user',
      JSON.stringify({ userId: 5, fullName: 'Priya Kulkarni', role: 'CUSTOMER' })
    );
    portalService.cartService.getCart.mockResolvedValue({
      id: 1,
      totalItems: 2,
      subtotal: 1098,
      estimatedDeliveryCharge: 0,
      estimatedTotal: 1098,
      items: [
        {
          id: 10,
          productId: 1,
          productName: 'Handwoven Bamboo Basket',
          shgGroupName: 'Savitribai SHG',
          unitPrice: 549,
          quantity: 2,
          availableStock: 10,
          lineTotal: 1098
        }
      ]
    });

    renderAt('/cart');
    expect(await screen.findByText('Handwoven Bamboo Basket')).toBeInTheDocument();
    expect(screen.getByText('Proceed to Checkout')).toBeInTheDocument();
  });

  it('renders SHG Dashboard with pending verification notice', async () => {
    localStorage.setItem('mssp_token', 'shg-jwt');
    localStorage.setItem(
      'mssp_user',
      JSON.stringify({ userId: 4, fullName: 'Meera Jadhav', role: 'SHG' })
    );

    renderAt('/shg/dashboard');
    expect(await screen.findByText('Rajmata Jijau Hastakala Bachat Gat')).toBeInTheDocument();
    expect(screen.getByText(/pending administrator verification/i)).toBeInTheDocument();
  });

  it('renders Admin Dashboard statistics and protects route from unauthenticated users', async () => {
    renderAt('/admin/dashboard');
    expect(screen.getByText(/Welcome Back/i)).toBeInTheDocument();

    localStorage.setItem('mssp_token', 'admin-jwt');
    localStorage.setItem(
      'mssp_user',
      JSON.stringify({ userId: 1, fullName: 'Portal Administrator', role: 'ADMIN' })
    );

    renderAt('/admin/dashboard');
    expect(await screen.findByText('Platform Admin Dashboard')).toBeInTheDocument();
    expect(await screen.findByText(/Pending Approvals: 1/i)).toBeInTheDocument();
  });
});
