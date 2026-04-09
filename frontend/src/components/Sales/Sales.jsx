import React, { useState, useCallback } from 'react';
import { salesService, medicineService, batchService } from '../../services';
import { useFetch } from '../../hooks/useFetch';
import toast from 'react-hot-toast';
import { Plus, Trash2, ShoppingCart, ChevronLeft, ChevronRight, Receipt } from 'lucide-react';
import './Sales.css';

function CreateSaleModal({ onClose, onSaved }) {
  const [items, setItems] = useState([{ medicineId: '', batchId: '', quantity: 1 }]);
  const [loading, setLoading] = useState(false);
  const [medicineSearch, setMedicineSearch] = useState({});
  const [medicineResults, setMedicineResults] = useState({});
  const [batches, setBatches] = useState({});

  const searchMedicine = async (idx, keyword) => {
    setMedicineSearch(s => ({ ...s, [idx]: keyword }));
    if (keyword.length < 2) { setMedicineResults(r => ({ ...r, [idx]: [] })); return; }
    try {
      const res = await medicineService.search(keyword);
      setMedicineResults(r => ({ ...r, [idx]: res.data?.data?.content || [] }));
    } catch {}
  };

  const selectMedicine = async (idx, medicine) => {
    setMedicineSearch(s => ({ ...s, [idx]: medicine.name }));
    setMedicineResults(r => ({ ...r, [idx]: [] }));
    const newItems = [...items];
    newItems[idx] = { ...newItems[idx], medicineId: medicine.medicineId, batchId: '', _medicine: medicine };
    setItems(newItems);
    // Load batches
    try {
      const res = await batchService.getByMedicine(medicine.medicineId);
      const available = (res.data?.data || []).filter(b => b.quantity > 0 && new Date(b.expiryDate) > new Date());
      setBatches(b => ({ ...b, [idx]: available }));
    } catch {}
  };

  const updateItem = (idx, field, value) => {
    const newItems = [...items];
    newItems[idx] = { ...newItems[idx], [field]: value };
    setItems(newItems);
  };

  const addItem = () => setItems(i => [...i, { medicineId: '', batchId: '', quantity: 1 }]);
  const removeItem = (idx) => setItems(i => i.filter((_, j) => j !== idx));

  const calcTotal = () => items.reduce((sum, item) => {
    const price = item._medicine?.price || 0;
    return sum + (price * (item.quantity || 0));
  }, 0);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const validItems = items.filter(i => i.medicineId && i.batchId && i.quantity > 0);
    if (validItems.length === 0) { toast.error('Add at least one valid item'); return; }
    setLoading(true);
    try {
      await salesService.create({
        items: validItems.map(i => ({
          medicineId: i.medicineId,
          batchId: Number(i.batchId),
          quantity: Number(i.quantity)
        }))
      });
      toast.success('Sale created successfully!');
      onSaved();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to create sale');
    } finally { setLoading(false); }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" style={{ maxWidth: 640 }} onClick={e => e.stopPropagation()}>
        <h3 className="modal-title">New Sale / Bill</h3>
        <form onSubmit={handleSubmit}>
          <div className="sale-items-list">
            {items.map((item, idx) => (
              <div key={idx} className="sale-item-row">
                <div className="sale-item-num">{idx + 1}</div>
                <div style={{ flex: 2, position: 'relative' }}>
                  <label className="form-label">Medicine</label>
                  <input
                    className="form-input"
                    placeholder="Search medicine..."
                    value={medicineSearch[idx] || ''}
                    onChange={e => searchMedicine(idx, e.target.value)}
                  />
                  {medicineResults[idx]?.length > 0 && (
                    <div className="med-dropdown">
                      {medicineResults[idx].map(m => (
                        <div key={m.medicineId} className="med-dropdown-item" onClick={() => selectMedicine(idx, m)}>
                          <span>{m.name}</span>
                          <span className="text-muted text-sm">₹{m.price} · Stock: {m.quantityInStock}</span>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
                <div style={{ flex: 1 }}>
                  <label className="form-label">Batch</label>
                  <select
                    className="form-input"
                    value={item.batchId}
                    onChange={e => updateItem(idx, 'batchId', e.target.value)}
                    disabled={!batches[idx]?.length}
                  >
                    <option value="">Select batch</option>
                    {(batches[idx] || []).map(b => (
                      <option key={b.batchId} value={b.batchId}>
                        {b.batchNumber} (qty: {b.quantity}, exp: {b.expiryDate})
                      </option>
                    ))}
                  </select>
                </div>
                <div style={{ width: 80 }}>
                  <label className="form-label">Qty</label>
                  <input
                    className="form-input"
                    type="number"
                    min="1"
                    value={item.quantity}
                    onChange={e => updateItem(idx, 'quantity', e.target.value)}
                  />
                </div>
                <div style={{ width: 80 }}>
                  <label className="form-label">Subtotal</label>
                  <div className="sale-subtotal">
                    ₹{((item._medicine?.price || 0) * (item.quantity || 0)).toFixed(2)}
                  </div>
                </div>
                {items.length > 1 && (
                  <button type="button" className="btn btn-danger btn-icon btn-sm" style={{ marginTop: 18 }} onClick={() => removeItem(idx)}>
                    <Trash2 size={13} />
                  </button>
                )}
              </div>
            ))}
          </div>

          <button type="button" className="btn btn-ghost btn-sm" onClick={addItem} style={{ marginTop: 8 }}>
            <Plus size={13} /> Add Item
          </button>

          <div className="sale-total">
            <span>Total Amount</span>
            <span className="sale-total-value">₹{calcTotal().toFixed(2)}</span>
          </div>

          <div className="modal-footer">
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? <span className="spinner" style={{ width: 14, height: 14 }} /> : <><Receipt size={14} /> Create Bill</>}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

function SaleDetailModal({ saleId, onClose }) {
  const { data, loading } = useFetch(() => salesService.getById(saleId), [saleId]);
  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" style={{ maxWidth: 560 }} onClick={e => e.stopPropagation()}>
        <h3 className="modal-title">Bill #{saleId}</h3>
        {loading ? <div className="spinner" style={{ margin: '20px auto' }} /> : data && (
          <>
            <div className="bill-meta">
              <div><span className="text-muted">Sold by:</span> {data.soldBy}</div>
              <div><span className="text-muted">Date:</span> {new Date(data.saleDate).toLocaleString('en-IN')}</div>
            </div>
            <div className="table-wrap" style={{ marginTop: 16 }}>
              <table>
                <thead>
                  <tr><th>Medicine</th><th>Batch</th><th>Qty</th><th>Unit Price</th><th>Subtotal</th></tr>
                </thead>
                <tbody>
                  {data.items?.map(item => (
                    <tr key={item.saleItemId}>
                      <td style={{ color: 'var(--text)' }}>{item.medicineName}</td>
                      <td className="font-mono text-sm">{item.batchNumber}</td>
                      <td>{item.quantitySold}</td>
                      <td>₹{Number(item.unitPrice).toFixed(2)}</td>
                      <td style={{ color: 'var(--accent)', fontWeight: 600 }}>₹{Number(item.subtotal).toFixed(2)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="sale-total" style={{ marginTop: 16 }}>
              <span>Total</span>
              <span className="sale-total-value">₹{Number(data.totalAmount).toFixed(2)}</span>
            </div>
          </>
        )}
        <div className="modal-footer">
          <button className="btn btn-ghost" onClick={onClose}>Close</button>
        </div>
      </div>
    </div>
  );
}

export default function Sales() {
  const [page, setPage] = useState(0);
  const [modal, setModal] = useState(null);

  const { data, loading, refetch } = useFetch(
    useCallback(() => salesService.getAll(page), [page]),
    [page]
  );

  const sales = data?.content || [];
  const totalPages = data?.totalPages || 0;

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Sales</h1>
          <p className="page-subtitle">{data?.totalElements || 0} total transactions</p>
        </div>
        <button className="btn btn-primary" onClick={() => setModal({ type: 'create' })}>
          <ShoppingCart size={15} /> New Sale
        </button>
      </div>

      <div className="card">
        {loading ? (
          <div style={{ display: 'flex', justifyContent: 'center', padding: 40 }}>
            <div className="spinner" style={{ width: 28, height: 28 }} />
          </div>
        ) : sales.length === 0 ? (
          <div className="empty-state">
            <ShoppingCart size={40} />
            <p>No sales recorded yet</p>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Bill #</th>
                  <th>Date & Time</th>
                  <th>Sold By</th>
                  <th>Total Amount</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {sales.map(s => (
                  <tr key={s.saleId}>
                    <td className="font-mono" style={{ color: 'var(--accent)' }}>#{s.saleId}</td>
                    <td>{new Date(s.saleDate).toLocaleString('en-IN')}</td>
                    <td>{s.user?.username || '—'}</td>
                    <td style={{ color: 'var(--text)', fontWeight: 600 }}>₹{Number(s.totalAmount).toFixed(2)}</td>
                    <td>
                      <button className="btn btn-ghost btn-sm" onClick={() => setModal({ type: 'detail', saleId: s.saleId })}>
                        <Receipt size={13} /> View Bill
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {totalPages > 1 && (
          <div className="pagination">
            <button className="btn btn-ghost btn-sm" disabled={page === 0} onClick={() => setPage(p => p - 1)}>
              <ChevronLeft size={14} /> Prev
            </button>
            <span className="text-muted text-sm">Page {page + 1} of {totalPages}</span>
            <button className="btn btn-ghost btn-sm" disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}>
              Next <ChevronRight size={14} />
            </button>
          </div>
        )}
      </div>

      {modal?.type === 'create' && (
        <CreateSaleModal onClose={() => setModal(null)} onSaved={() => { setModal(null); refetch(); }} />
      )}
      {modal?.type === 'detail' && (
        <SaleDetailModal saleId={modal.saleId} onClose={() => setModal(null)} />
      )}
    </div>
  );
}
