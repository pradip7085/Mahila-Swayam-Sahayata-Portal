import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useCart } from '../../context/CartContext';
import { useLanguage } from '../../context/LanguageContext';
import { customerService, orderService } from '../../services/portalService';
import { formatCurrency } from '../../utils/formatters';

export default function CheckoutPage() {
  const { cart, refreshCart } = useCart();
  const { t } = useLanguage();
  const navigate = useNavigate();

  const [addresses, setAddresses] = useState([]);
  const [selectedAddressId, setSelectedAddressId] = useState('');
  const [useNewAddress, setUseNewAddress] = useState(false);
  const [newAddress, setNewAddress] = useState({
    recipientName: '',
    phone: '',
    addressLine1: '',
    villageOrCity: '',
    taluka: '',
    district: '',
    state: 'Maharashtra',
    pincode: '',
    landmark: '',
    defaultAddress: true
  });
  const [paymentMethod, setPaymentMethod] = useState('COD');
  const [notes, setNotes] = useState('');
  const [error, setError] = useState('');
  const [placing, setPlacing] = useState(false);

  useEffect(() => {
    customerService
      .getAddresses()
      .then((list) => {
        setAddresses(list || []);
        if (list && list.length > 0) {
          setSelectedAddressId(String(list[0].id));
        } else {
          setUseNewAddress(true);
        }
      })
      .catch(() => setUseNewAddress(true));
  }, []);

  const handlePlaceOrder = async (e) => {
    e.preventDefault();
    setError('');
    setPlacing(true);
    try {
      const payload = {
        paymentMethod,
        notes,
        ...(useNewAddress ? { newAddress } : { addressId: Number(selectedAddressId) })
      };
      const order = await orderService.placeOrder(payload);
      await refreshCart();
      navigate(`/customer/orders/${order.id}`, { state: { newlyPlaced: true } });
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to place order');
    } finally {
      setPlacing(false);
    }
  };

  const items = cart?.items || [];
  if (items.length === 0) {
    return (
      <div className="container py-5 text-center">
        <div className="portal-card p-5">
          <h5>Your cart is empty.</h5>
          <Link to="/products" className="btn btn-portal-primary mt-3">{t.cart.browseNow}</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container py-4">
      <h2 className="fw-bold text-success mb-4">{t.checkout.title}</h2>
      {error && <div className="alert alert-danger">{error}</div>}

      <form onSubmit={handlePlaceOrder} className="row g-4">
        <div className="col-lg-8 d-grid gap-4">
          {/* Address Section */}
          <div className="portal-card p-4">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h5 className="fw-bold mb-0">{t.checkout.selectAddress}</h5>
              {addresses.length > 0 && (
                <button
                  type="button"
                  className="btn btn-sm btn-outline-success"
                  onClick={() => setUseNewAddress(!useNewAddress)}
                >
                  {useNewAddress ? 'Use Saved Address' : t.checkout.addNewAddress}
                </button>
              )}
            </div>

            {!useNewAddress && addresses.length > 0 ? (
              <div className="d-grid gap-2">
                {addresses.map((addr) => (
                  <label key={addr.id} className="border rounded-4 p-3 d-flex align-items-start gap-3" style={{ cursor: 'pointer' }}>
                    <input
                      type="radio"
                      name="address"
                      checked={selectedAddressId === String(addr.id)}
                      onChange={() => setSelectedAddressId(String(addr.id))}
                      className="form-check-input mt-1"
                    />
                    <div>
                      <div className="fw-semibold">{addr.recipientName} • {addr.phone}</div>
                      <div className="small text-muted">{addr.formattedAddress}</div>
                    </div>
                  </label>
                ))}
              </div>
            ) : (
              <div className="row g-3">
                <div className="col-md-6">
                  <label className="form-label small fw-semibold">Recipient Name *</label>
                  <input type="text" required className="form-control" value={newAddress.recipientName} onChange={(e) => setNewAddress({ ...newAddress, recipientName: e.target.value })} />
                </div>
                <div className="col-md-6">
                  <label className="form-label small fw-semibold">Mobile Number *</label>
                  <input type="tel" required pattern="[6-9][0-9]{9}" className="form-control" value={newAddress.phone} onChange={(e) => setNewAddress({ ...newAddress, phone: e.target.value })} />
                </div>
                <div className="col-12">
                  <label className="form-label small fw-semibold">Address Line 1 *</label>
                  <input type="text" required className="form-control" value={newAddress.addressLine1} onChange={(e) => setNewAddress({ ...newAddress, addressLine1: e.target.value })} />
                </div>
                <div className="col-md-4">
                  <label className="form-label small fw-semibold">Village / City *</label>
                  <input type="text" required className="form-control" value={newAddress.villageOrCity} onChange={(e) => setNewAddress({ ...newAddress, villageOrCity: e.target.value })} />
                </div>
                <div className="col-md-4">
                  <label className="form-label small fw-semibold">Taluka</label>
                  <input type="text" className="form-control" value={newAddress.taluka} onChange={(e) => setNewAddress({ ...newAddress, taluka: e.target.value })} />
                </div>
                <div className="col-md-4">
                  <label className="form-label small fw-semibold">District *</label>
                  <input type="text" required className="form-control" value={newAddress.district} onChange={(e) => setNewAddress({ ...newAddress, district: e.target.value })} />
                </div>
                <div className="col-md-6">
                  <label className="form-label small fw-semibold">State *</label>
                  <input type="text" required className="form-control" value={newAddress.state} onChange={(e) => setNewAddress({ ...newAddress, state: e.target.value })} />
                </div>
                <div className="col-md-6">
                  <label className="form-label small fw-semibold">Pincode *</label>
                  <input type="text" required pattern="\d{6}" className="form-control" value={newAddress.pincode} onChange={(e) => setNewAddress({ ...newAddress, pincode: e.target.value })} />
                </div>
              </div>
            )}
          </div>

          {/* Payment Method */}
          <div className="portal-card p-4">
            <h5 className="fw-bold mb-3">{t.checkout.paymentMethod}</h5>
            <div className="d-grid gap-3">
              <label className="border rounded-4 p-3 d-flex align-items-start gap-3" style={{ cursor: 'pointer' }}>
                <input type="radio" name="pay" checked={paymentMethod === 'COD'} onChange={() => setPaymentMethod('COD')} className="form-check-input mt-1" />
                <div>
                  <div className="fw-semibold text-success">{t.checkout.cod}</div>
                  <div className="small text-muted">{t.checkout.codDesc}</div>
                </div>
              </label>
              <label className="border rounded-4 p-3 d-flex align-items-start gap-3" style={{ cursor: 'pointer' }}>
                <input type="radio" name="pay" checked={paymentMethod === 'ONLINE'} onChange={() => setPaymentMethod('ONLINE')} className="form-check-input mt-1" />
                <div>
                  <div className="fw-semibold">{t.checkout.online}</div>
                  <div className="small text-muted">{t.checkout.onlineDesc}</div>
                </div>
              </label>
            </div>
            <div className="mt-3">
              <label className="form-label small fw-semibold">Delivery Notes (Optional)</label>
              <input type="text" className="form-control" value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="e.g., Call before delivery" />
            </div>
          </div>
        </div>

        <div className="col-lg-4">
          <div className="portal-card p-4">
            <h5 className="fw-bold mb-3">Order Summary ({cart.totalItems} items)</h5>
            {items.map((item) => (
              <div key={item.id} className="d-flex justify-content-between small mb-2">
                <span>{item.productName} × {item.quantity}</span>
                <span className="fw-semibold">{formatCurrency(item.lineTotal)}</span>
              </div>
            ))}
            <hr />
            <div className="d-flex justify-content-between mb-2">
              <span>{t.cart.subtotal}</span>
              <span>{formatCurrency(cart.subtotal)}</span>
            </div>
            <div className="d-flex justify-content-between mb-2">
              <span>{t.cart.delivery}</span>
              <span>{Number(cart.estimatedDeliveryCharge) === 0 ? t.cart.free : formatCurrency(cart.estimatedDeliveryCharge)}</span>
            </div>
            <hr />
            <div className="d-flex justify-content-between fs-5 fw-bold mb-4">
              <span>{t.cart.total}</span>
              <span className="text-success">{formatCurrency(cart.estimatedTotal)}</span>
            </div>
            <button type="submit" disabled={placing} className="btn btn-portal-saffron btn-lg w-100">
              {placing ? t.common.loading : t.checkout.placeOrder}
            </button>
          </div>
        </div>
      </form>
    </div>
  );
}
