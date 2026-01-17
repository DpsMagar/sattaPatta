// app/admin/AddProductModal.tsx
type AddProductModalProps = {
    isOpen: boolean;
    onClose: () => void;
};

export default function AddProductModal({
                                            isOpen,
                                            onClose,
                                        }: AddProductModalProps) {
    if (!isOpen) return null;

    return (
        <>
            <style>{`
        .modal-overlay {
          position: fixed;
          inset: 0;
          background: rgba(0, 0, 0, 0.4);
          display: flex;
          align-items: center;
          justify-content: center;
          z-index: 1000;
        }

        .modal {
          background: white;
          width: 520px;
          border-radius: 12px;
          padding: 20px;
          border: 1px solid #e5e7eb;
        }

        .modal-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 16px;
        }

        .modal-header h2 {
          font-size: 18px;
          font-weight: 600;
        }

        .close-btn {
          background: none;
          border: none;
          font-size: 20px;
          cursor: pointer;
        }

        .form-group {
          margin-bottom: 12px;
        }

        .form-group label {
          display: block;
          font-size: 13px;
          margin-bottom: 4px;
          color: #374151;
        }

        .form-group input,
        .form-group select,
        .form-group textarea {
          width: 100%;
          padding: 8px 10px;
          border-radius: 8px;
          border: 1px solid #d1d5db;
          font-size: 14px;
        }

        textarea {
          resize: vertical;
          min-height: 80px;
        }

        .row {
          display: flex;
          gap: 12px;
        }

        .row .form-group {
          flex: 1;
        }

        .modal-footer {
          display: flex;
          justify-content: flex-end;
          gap: 10px;
          margin-top: 16px;
        }

        .btn {
          padding: 8px 14px;
          font-size: 14px;
          border-radius: 8px;
          cursor: pointer;
          border: none;
        }

        .btn-cancel {
          background: #f3f4f6;
        }

        .btn-primary {
          background: #111827;
          color: white;
        }
      `}</style>

            <div className="modal-overlay">
                <div className="modal">
                    <div className="modal-header">
                        <h2>Add Product</h2>
                        <button className="close-btn" onClick={onClose}>
                            ×
                        </button>
                    </div>

                    <form>
                        <div className="form-group">
                            <label>Product Name</label>
                            <input type="text" placeholder="Vintage Denim Jacket" />
                        </div>

                        <div className="row">
                            <div className="form-group">
                                <label>Category</label>
                                <select>
                                    <option>Jackets</option>
                                    <option>T-Shirts</option>
                                    <option>Hoodies</option>
                                    <option>Jeans</option>
                                </select>
                            </div>

                            <div className="form-group">
                                <label>Condition</label>
                                <select>
                                    <option>New</option>
                                    <option>Good</option>
                                    <option>Used</option>
                                </select>
                            </div>
                        </div>

                        <div className="row">
                            <div className="form-group">
                                <label>Price ($)</label>
                                <input type="number" placeholder="120" />
                            </div>

                            <div className="form-group">
                                <label>Stock</label>
                                <input type="number" placeholder="10" />
                            </div>
                        </div>

                        <div className="form-group">
                            <label>Description</label>
                            <textarea placeholder="Describe the product condition and details..." />
                        </div>

                        <div className="form-group">
                            <label>Product Image</label>
                            <input type="file" />
                        </div>

                        <div className="modal-footer">
                            <button
                                type="button"
                                className="btn btn-cancel"
                                onClick={onClose}
                            >
                                Cancel
                            </button>
                            <button type="submit" className="btn btn-primary">
                                Save Product
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </>
    );
}
