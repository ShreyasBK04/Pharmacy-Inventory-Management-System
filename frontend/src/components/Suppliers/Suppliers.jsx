import React, { useState, useCallback } from 'react';
import { supplierService } from '../../services';
import { useFetch } from '../../hooks/useFetch';
import toast from 'react-hot-toast';
import { Plus, Edit2, Trash2, Truck, ChevronLeft, ChevronRight } from 'lucide-react';

const EMPTY = { name: '', contactNumber: '', email: '', address: '' };

function SupplierModal({ supplier, onClose, onSaved }) {
  const [form, setForm] = useState(supplier
    ? { name: supplier.name, contactNumber: supplier.contactNumber || '', email: supplier.email || '', address: supplier.address || '' }
    : EMPTY);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      if (supplier) await supplierService.update(supplier.supplierId, form);
      else await supplierService.create(form);
      toast.success(supplier ? 'Supplier updated!' : 'Supplier added!');
      onSaved();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to save supplier');
    } finally { setLoading(false); }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={e => e.stopPropagation()}>
        <h3 className="modal-title">{supplier ? 'Edit Supplier' : 'Add Supplier'}</h3>
        <form onSubmit={handleSubmit}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            <div className="form-group">
              <label className="form-label">Name *</label>
              <input className="form-input" value={form.name} onChange={e => setForm(f => ({ ...f, name: e.target.value }))} required />
            </div>
            <div className="form-group">
              <label className="form-label">Contact Number</label>
              <input className="form-input" value={form.contactNumber} onChange={e => setForm(f => ({ ...f, contactNumber: e.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Email</label>
              <input className="form-input" type="email" value={form.email} onChange={e => setForm(f => ({ ...f, email: e.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Address</label>
              <input className="form-input" value={form.address} onChange={e => setForm(f => ({ ...f, address: e.target.value }))} />
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? <span className="spinner" style={{ width: 14, height: 14 }} /> : (supplier ? 'Update' : 'Add Supplier')}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default function Suppliers() {
  const [page, setPage] = useState(0);
  const [modal, setModal] = useState(null);
  const fetcher = useCallback(() => supplierService.getAll(page), [page]);
  const { data, loading, refetch } = useFetch(fetcher, [page]);
  const suppliers = data?.content || [];
  const totalPages = data?.totalPages || 0;

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Delete supplier "${name}"?`)) return;
    try {
      await supplierService.delete(id);
      toast.success('Supplier deleted');
      refetch();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to delete');
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Suppliers</h1>
          <p className="page-subtitle">{data?.totalElements || 0} suppliers</p>
        </div>
        <button className="btn btn-primary" onClick={() => setModal({ type: 'add' })}>
          <Plus size={15} /> Add Supplier
        </button>
      </div>

      <div className="card">
        {loading ? (
          <div style={{ display: 'flex', justifyContent: 'center', padding: 40 }}>
            <div className="spinner" style={{ width: 28, height: 28 }} />
          </div>
        ) : suppliers.length === 0 ? (
          <div className="empty-state"><Truck size={40} /><p>No suppliers yet</p></div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Name</th><th>Contact</th><th>Email</th><th>Address</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {suppliers.map(s => (
                  <tr key={s.supplierId}>
                    <td style={{ color: 'var(--text)', fontWeight: 500 }}>{s.name}</td>
                    <td>{s.contactNumber || '—'}</td>
                    <td>{s.email || '—'}</td>
                    <td>{s.address || '—'}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn btn-ghost btn-sm btn-icon" onClick={() => setModal({ type: 'edit', supplier: s })}>
                          <Edit2 size={13} />
                        </button>
                        <button className="btn btn-danger btn-sm btn-icon" onClick={() => handleDelete(s.supplierId, s.name)}>
                          <Trash2 size={13} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {totalPages > 1 && (
          <div className="pagination">
            <button className="btn btn-ghost btn-sm" disabled={page === 0} onClick={() => setPage(p => p - 1)}><ChevronLeft size={14} /> Prev</button>
            <span className="text-muted text-sm">Page {page + 1} of {totalPages}</span>
            <button className="btn btn-ghost btn-sm" disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}>Next <ChevronRight size={14} /></button>
          </div>
        )}
      </div>

      {modal?.type === 'add' && <SupplierModal onClose={() => setModal(null)} onSaved={() => { setModal(null); refetch(); }} />}
      {modal?.type === 'edit' && <SupplierModal supplier={modal.supplier} onClose={() => setModal(null)} onSaved={() => { setModal(null); refetch(); }} />}
    </div>
  );
}
