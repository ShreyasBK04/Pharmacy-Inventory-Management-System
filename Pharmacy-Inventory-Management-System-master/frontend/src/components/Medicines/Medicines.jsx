import React, { useState, useCallback } from 'react';
import { medicineService, batchService } from '../../services';
import { useFetch } from '../../hooks/useFetch';
import toast from 'react-hot-toast';
import {
  Plus,
  Search,
  Edit2,
  Trash2,
  ChevronLeft,
  ChevronRight,
  Package
} from 'lucide-react';

import './Medicines.css';

const EMPTY_FORM = {
  name: '',
  category: '',
  manufacturer: '',
  price: '',
  quantityInStock: '',
  reorderLevel: ''
};

const EMPTY_BATCH = {
  medicineId: '',
  batchNumber: '',
  expiryDate: '',
  quantity: '',
  manufacturingDate: '',
  supplierId: '',
  purchasePrice: ''
};

function MedicineModal({ medicine, onClose, onSaved }) {
  const [form, setForm] = useState(
    medicine
      ? {
          name: medicine.name,
          category: medicine.category,
          manufacturer: medicine.manufacturer || '',
          price: medicine.price,
          quantityInStock: medicine.quantityInStock,
          reorderLevel: medicine.reorderLevel
        }
      : EMPTY_FORM
  );

  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      if (medicine) {
        await medicineService.update(
          medicine.medicineId,
          form
        );
      } else {
        await medicineService.create(form);
      }

      toast.success(
        medicine
          ? 'Medicine updated!'
          : 'Medicine added!'
      );

      onSaved();

    } catch (err) {
      toast.error(
        err.response?.data?.message ||
          'Failed to save medicine'
      );

    } finally {
      setLoading(false);
    }
  };

  return (
    <div
      className="modal-overlay"
      onClick={onClose}
    >
      <div
        className="modal"
        onClick={(e) => e.stopPropagation()}
      >
        <h3 className="modal-title">
          {medicine
            ? 'Edit Medicine'
            : 'Add New Medicine'}
        </h3>

        <form onSubmit={handleSubmit}>
          <div
            className="grid grid-2"
            style={{
              gap: 14,
              marginBottom: 14
            }}
          >
            <div className="form-group">
              <label className="form-label">
                Name *
              </label>

              <input
                className="form-input"
                value={form.name}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    name: e.target.value
                  }))
                }
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Category *
              </label>

              <input
                className="form-input"
                value={form.category}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    category: e.target.value
                  }))
                }
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Manufacturer
              </label>

              <input
                className="form-input"
                value={form.manufacturer}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    manufacturer:
                      e.target.value
                  }))
                }
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Price (₹) *
              </label>

              <input
                className="form-input"
                type="number"
                step="0.01"
                min="0.01"
                value={form.price}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    price: e.target.value
                  }))
                }
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Stock Quantity *
              </label>

              <input
                className="form-input"
                type="number"
                min="0"
                value={form.quantityInStock}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    quantityInStock:
                      e.target.value
                  }))
                }
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Reorder Level *
              </label>

              <input
                className="form-input"
                type="number"
                min="1"
                value={form.reorderLevel}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    reorderLevel:
                      e.target.value
                  }))
                }
                required
              />
            </div>
          </div>

          <div className="modal-footer">
            <button
              type="button"
              className="btn btn-ghost"
              onClick={onClose}
            >
              Cancel
            </button>

            <button
              type="submit"
              className="btn btn-primary"
              disabled={loading}
            >
              {loading ? (
                <span
                  className="spinner"
                  style={{
                    width: 14,
                    height: 14
                  }}
                />
              ) : medicine ? (
                'Update'
              ) : (
                'Add Medicine'
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

function BatchModal({
  medicine,
  onClose,
  onSaved
}) {
  const [form, setForm] = useState({
    ...EMPTY_BATCH,
    medicineId: medicine.medicineId
  });

  const [loading, setLoading] =
    useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      await batchService.create(form);

      toast.success(
        'Batch added and stock updated!'
      );

      onSaved();

    } catch (err) {
      toast.error(
        err.response?.data?.message ||
          'Failed to add batch'
      );

    } finally {
      setLoading(false);
    }
  };

  return (
    <div
      className="modal-overlay"
      onClick={onClose}
    >
      <div
        className="modal"
        onClick={(e) => e.stopPropagation()}
      >
        <h3 className="modal-title">
          Add Batch — {medicine.name}
        </h3>

        <form onSubmit={handleSubmit}>
          <div
            className="grid grid-2"
            style={{
              gap: 14,
              marginBottom: 14
            }}
          >
            <div className="form-group">
              <label className="form-label">
                Batch Number *
              </label>

              <input
                className="form-input"
                value={form.batchNumber}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    batchNumber:
                      e.target.value
                  }))
                }
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Quantity *
              </label>

              <input
                className="form-input"
                type="number"
                min="1"
                value={form.quantity}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    quantity:
                      e.target.value
                  }))
                }
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Expiry Date *
              </label>

              <input
                className="form-input"
                type="date"
                value={form.expiryDate}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    expiryDate:
                      e.target.value
                  }))
                }
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Manufacturing Date
              </label>

              <input
                className="form-input"
                type="date"
                value={
                  form.manufacturingDate
                }
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    manufacturingDate:
                      e.target.value
                  }))
                }
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Purchase Price (₹)
              </label>

              <input
                className="form-input"
                type="number"
                step="0.01"
                value={form.purchasePrice}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    purchasePrice:
                      e.target.value
                  }))
                }
              />
            </div>

            <div className="form-group">
              <label className="form-label">
                Supplier ID
              </label>

              <input
                className="form-input"
                type="number"
                value={form.supplierId}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    supplierId:
                      e.target.value
                  }))
                }
              />
            </div>
          </div>

          <div className="modal-footer">
            <button
              type="button"
              className="btn btn-ghost"
              onClick={onClose}
            >
              Cancel
            </button>

            <button
              type="submit"
              className="btn btn-primary"
              disabled={loading}
            >
              {loading ? (
                <span
                  className="spinner"
                  style={{
                    width: 14,
                    height: 14
                  }}
                />
              ) : (
                'Add Batch'
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default function Medicines() {
  const [page, setPage] = useState(0);

  const [search, setSearch] =
    useState('');

  const [searchInput, setSearchInput] =
    useState('');

  const [modal, setModal] =
    useState(null);

  const fetcher = useCallback(
    () =>
      search
        ? medicineService.search(
            search,
            page
          )
        : medicineService.getAll(page),
    [page, search]
  );

  const {
    data,
    loading,
    refetch
  } = useFetch(fetcher, [page, search]);

  const medicines =
    data?.content || [];

  const totalPages =
    data?.totalPages || 0;

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    setSearch(searchInput);
  };

  const handleDelete = async (
    id,
    name
  ) => {
    if (
      !window.confirm(
        `Delete "${name}"?`
      )
    ) {
      return;
    }

    try {
      await medicineService.delete(id);

      toast.success(
        'Medicine deleted'
      );

      refetch();

    } catch (err) {
      toast.error(
        err.response?.data?.message ||
          'Failed to delete'
      );
    }
  };

  const closeModal = () =>
    setModal(null);

  const onSaved = () => {
    closeModal();
    refetch();
  };

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">
            Medicines
          </h1>

          <p className="page-subtitle">
            {data?.totalElements || 0}{' '}
            medicines in inventory
          </p>
        </div>

        <button
          className="btn btn-primary"
          onClick={() =>
            setModal({ type: 'add' })
          }
        >
          <Plus size={15} />
          Add Medicine
        </button>
      </div>

      <div
        className="card"
        style={{ marginBottom: 16 }}
      >
        <form
          onSubmit={handleSearch}
          style={{
            display: 'flex',
            gap: 10
          }}
        >
          <div
            className="search-bar"
            style={{ flex: 1 }}
          >
            <Search
              size={14}
              color="var(--text-dim)"
            />

            <input
              placeholder="Search medicines..."
              value={searchInput}
              onChange={(e) =>
                setSearchInput(
                  e.target.value
                )
              }
            />
          </div>

          <button
            type="submit"
            className="btn btn-ghost"
          >
            Search
          </button>
        </form>
      </div>

      <div className="card">
        {loading ? (
          <div
            style={{
              display: 'flex',
              justifyContent:
                'center',
              padding: 40
            }}
          >
            <div
              className="spinner"
              style={{
                width: 28,
                height: 28
              }}
            />
          </div>
        ) : medicines.length === 0 ? (
          <div className="empty-state">
            <Package size={40} />
            <p>No medicines found</p>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Category</th>
                  <th>Manufacturer</th>
                  <th>Price</th>
                  <th>Stock</th>
                  <th>Reorder</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {medicines.map((m) => {
                  const isLow =
                    m.quantityInStock <
                    m.reorderLevel;

                  const isOut =
                    m.quantityInStock ===
                    0;

                  return (
                    <tr
                      key={m.medicineId}
                    >
                      <td>
                        {m.name}
                      </td>

                      <td>
                        {m.category}
                      </td>

                      <td>
                        {m.manufacturer ||
                          '—'}
                      </td>

                      <td>
                        ₹
                        {Number(
                          m.price
                        ).toFixed(2)}
                      </td>

                      <td>
                        {
                          m.quantityInStock
                        }
                      </td>

                      <td>
                        {
                          m.reorderLevel
                        }
                      </td>

                      <td>
                        {isOut ? (
                          <span className="badge badge-danger">
                            Out of Stock
                          </span>
                        ) : isLow ? (
                          <span className="badge badge-warning">
                            Low Stock
                          </span>
                        ) : (
                          <span className="badge badge-success">
                            In Stock
                          </span>
                        )}
                      </td>

                      <td>
                        <div
                          style={{
                            display:
                              'flex',
                            gap: 6
                          }}
                        >
                          <button
                            className="btn btn-ghost btn-sm btn-icon"
                            onClick={() =>
                              setModal({
                                type:
                                  'batch',
                                medicine:
                                  m
                              })
                            }
                          >
                            <Plus size={13} />
                          </button>

                          <button
                            className="btn btn-ghost btn-sm btn-icon"
                            onClick={() =>
                              setModal({
                                type:
                                  'edit',
                                medicine:
                                  m
                              })
                            }
                          >
                            <Edit2 size={13} />
                          </button>

                          <button
                            className="btn btn-danger btn-sm btn-icon"
                            onClick={() =>
                              handleDelete(
                                m.medicineId,
                                m.name
                              )
                            }
                          >
                            <Trash2 size={13} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

        {totalPages > 1 && (
          <div className="pagination">
            <button
              className="btn btn-ghost btn-sm"
              disabled={page === 0}
              onClick={() =>
                setPage((p) => p - 1)
              }
            >
              <ChevronLeft size={14} />
              Prev
            </button>

            <span>
              Page {page + 1} of{' '}
              {totalPages}
            </span>

            <button
              className="btn btn-ghost btn-sm"
              disabled={
                page >= totalPages - 1
              }
              onClick={() =>
                setPage((p) => p + 1)
              }
            >
              Next
              <ChevronRight size={14} />
            </button>
          </div>
        )}
      </div>

      {modal?.type === 'add' && (
        <MedicineModal
          onClose={closeModal}
          onSaved={onSaved}
        />
      )}

      {modal?.type === 'edit' && (
        <MedicineModal
          medicine={modal.medicine}
          onClose={closeModal}
          onSaved={onSaved}
        />
      )}

      {modal?.type === 'batch' && (
        <BatchModal
          medicine={modal.medicine}
          onClose={closeModal}
          onSaved={onSaved}
        />
      )}
    </div>
  );
}