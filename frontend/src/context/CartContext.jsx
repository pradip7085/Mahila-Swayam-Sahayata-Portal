import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { cartService } from '../services/portalService';
import { useAuth } from './AuthContext';

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { isAuthenticated, user } = useAuth();
  const [cart, setCart] = useState(null);
  const [loading, setLoading] = useState(false);

  const refreshCart = useCallback(async () => {
    if (!isAuthenticated || user?.role === 'ADMIN') {
      setCart(null);
      return;
    }
    try {
      setLoading(true);
      const data = await cartService.getCart();
      setCart(data);
    } catch {
      setCart(null);
    } finally {
      setLoading(false);
    }
  }, [isAuthenticated, user?.role]);

  useEffect(() => {
    refreshCart();
  }, [refreshCart]);

  const addToCart = async (productId, quantity = 1) => {
    const updated = await cartService.addItem(productId, quantity);
    setCart(updated);
    return updated;
  };

  const updateQuantity = async (itemId, quantity) => {
    const updated = await cartService.updateQuantity(itemId, quantity);
    setCart(updated);
    return updated;
  };

  const removeItem = async (itemId) => {
    const updated = await cartService.removeItem(itemId);
    setCart(updated);
    return updated;
  };

  const clearCart = async () => {
    await cartService.clearCart();
    setCart({ items: [], totalItems: 0, subtotal: 0, estimatedDeliveryCharge: 0, estimatedTotal: 0 });
  };

  return (
    <CartContext.Provider
      value={{
        cart,
        loading,
        itemCount: cart?.totalItems || 0,
        refreshCart,
        addToCart,
        updateQuantity,
        removeItem,
        clearCart
      }}
    >
      {children}
    </CartContext.Provider>
  );
}

export function useCart() {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error('useCart must be used within CartProvider');
  return ctx;
}
