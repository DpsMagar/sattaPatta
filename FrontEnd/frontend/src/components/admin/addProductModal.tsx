"use client";

import { useState, FormEvent } from "react";
import { apiFetch } from "@/src/lib/api";

type AddProductModalProps = {
    isOpen: boolean;
    onClose: () => void;
    onCreated?: () => void;
};

type FormState = {
    name: string;
    category: string;
    customCategory: string;
    gender: "MALE" | "FEMALE" | "UNISEX" | "";
    listingType: "SELL" | "DONATE";
    price: string;
    itemAge: string;
    description: string;
    sellerPhone: string;
};

const defaultForm: FormState = {
    name: "",
    category: "",
    customCategory: "",
    gender: "UNISEX",
    listingType: "SELL",
    price: "",
    itemAge: "",
    description: "",
    sellerPhone: "",
};

const onlyDigits = (value: string, maxLength?: number) => {
    const digits = value.replace(/\D/g, "");
    return maxLength ? digits.slice(0, maxLength) : digits;
};

export default function AddProductModal({
                                            isOpen,
                                            onClose,
                                            onCreated,
                                        }: AddProductModalProps) {
    const [form, setForm] = useState<FormState>(defaultForm);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [feedback, setFeedback] = useState<string | null>(null);

    if (!isOpen) return null;

    const handleChange = (
        event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>,
    ) => {
        const { name, value } = event.target;
        const nextValue = name === "price" || name === "itemAge"
            ? onlyDigits(value)
            : name === "sellerPhone"
                ? onlyDigits(value, 10)
                : value;
        setForm((prev) => ({ ...prev, [name]: nextValue }));
    };

    const handleSubmit = async (event: FormEvent) => {
        event.preventDefault();
        setIsSubmitting(true);
        setFeedback(null);
        try {
            if (form.category === "OTHER" && !form.customCategory.trim()) {
                setFeedback("Please specify the custom category.");
                setIsSubmitting(false);
                return;
            }
            if (form.sellerPhone && !/^(98|97|96)\d{8}$/.test(form.sellerPhone)) {
                setFeedback("Enter a valid 10-digit seller phone number.");
                setIsSubmitting(false);
                return;
            }

            const normalizedPrice = form.listingType === "DONATE" ? 0 : Number(form.price || 0);
            const payload = {
                name: form.name,
                category: form.category,
                customCategory: form.category === "OTHER" ? form.customCategory.trim() : undefined,
                gender: form.gender || undefined,
                description: form.description,
                price: normalizedPrice,
                itemAge: form.itemAge ? Number(form.itemAge) : 0,
                listingType: form.listingType,
                sellerPhone: form.sellerPhone.trim() || undefined,
            };

            await apiFetch("/admin/products", {
                method: "POST",
                body: JSON.stringify(payload),
            });
            setFeedback("Product saved successfully");
            setForm(defaultForm);
            onCreated?.();
            setTimeout(onClose, 1000);
        } catch (error) {
            setFeedback(error instanceof Error ? error.message : "Something went wrong. Please try again.");
            console.error(error);
        } finally {
            setIsSubmitting(false);
        }
    };

    return (
        <>
            <style>{`
        .modal-overlay {
          position: fixed;
          inset: 0;
          background: rgba(15, 23, 42, 0.45);
          backdrop-filter: blur(6px);
          display: flex;
          align-items: center;
          justify-content: center;
          z-index: 1000;
        }

        .modal {
          background: white;
          width: min(560px, 94vw);
          border-radius: 24px;
          padding: 28px;
          border: 1px solid #e5e7eb;
          box-shadow: 0 40px 80px rgba(15, 23, 42, 0.12);
        }

        .modal-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 20px;
        }

        .modal-header h2 {
          font-size: 20px;
          font-weight: 600;
        }

        .close-btn {
          background: none;
          border: none;
          font-size: 26px;
          cursor: pointer;
        }

        .form-group {
          margin-bottom: 16px;
        }

        .form-group label {
          display: block;
          font-size: 13px;
          margin-bottom: 6px;
          color: #374151;
          font-weight: 500;
        }

        .form-group input,
        .form-group select,
        .form-group textarea {
          width: 100%;
          padding: 10px 12px;
          border-radius: 12px;
          border: 1px solid #d1d5db;
          font-size: 15px;
          transition: border 0.2s ease, box-shadow 0.2s ease;
        }

        .form-group input:focus,
        .form-group select:focus,
        .form-group textarea:focus {
          outline: none;
          border-color: #111827;
          box-shadow: 0 0 0 3px rgba(17, 24, 39, 0.1);
        }

        textarea {
          resize: vertical;
          min-height: 80px;
        }

        .row {
          display: flex;
          gap: 16px;
          flex-wrap: wrap;
        }

        .row .form-group {
          flex: 1;
          min-width: 180px;
        }

        .modal-footer {
          display: flex;
          justify-content: space-between;
          gap: 10px;
          margin-top: 20px;
          align-items: center;
        }

        .btn {
          padding: 10px 16px;
          font-size: 15px;
          border-radius: 12px;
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

        .feedback {
          font-size: 14px;
          color: #065f46;
          margin-top: 4px;
        }

        .help-text {
          font-size: 12px;
          color: #6b7280;
          display: block;
          margin-top: 4px;
        }
      `}</style>

            <div className="modal-overlay">
                <div className="modal">
                    <div className="modal-header">
                        <div>
                            <p className="eyebrow">Product intake</p>
                            <h2>Add Product</h2>
                        </div>
                        <button className="close-btn" onClick={onClose}>
                            ×
                        </button>
                    </div>

                    <form onSubmit={handleSubmit}>
                        <div className="form-group">
                            <label>Product Name<span className="required-star">*</span></label>
                            <input
                                type="text"
                                name="name"
                                placeholder="Vintage Denim Jacket"
                                value={form.name}
                                onChange={handleChange}
                                maxLength={120}
                                required
                            />
                        </div>

                        <div className="row">
                            <div className="form-group">
                                <label>Category<span className="required-star">*</span></label>
                                <select name="category" value={form.category} onChange={handleChange} required>
                                    <option value="">Select category</option>
                                    <option value="JACKET">Jacket</option>
                                    <option value="SHOES">Shoes</option>
                                    <option value="PANTS">Pants</option>
                                    <option value="SHIRT">Shirt</option>
                                    <option value="TSHIRT">T-Shirt</option>
                                    <option value="SWEATER">Sweater</option>
                                    <option value="DRESS">Dress</option>
                                    <option value="SKIRT">Skirt</option>
                                    <option value="ACCESSORY">Accessory</option>
                                    <option value="OTHER">Other</option>
                                </select>
                                {form.category === "OTHER" && (
                                    <input
                                        type="text"
                                        name="customCategory"
                                        placeholder="Specify category"
                                        value={form.customCategory}
                                        onChange={handleChange}
                                        maxLength={100}
                                        required
                                        style={{ marginTop: 8 }}
                                    />
                                )}
                            </div>

                            <div className="form-group">
                                <label>Gender<span className="required-star">*</span></label>
                                <select name="gender" value={form.gender} onChange={handleChange} required>
                                    <option value="">Select gender</option>
                                    <option value="MALE">Male</option>
                                    <option value="FEMALE">Female</option>
                                    <option value="UNISEX">Unisex</option>
                                </select>
                            </div>
                        </div>

                        <div className="row">
                            <div className="form-group">
                                <label>Listing type<span className="required-star">*</span></label>
                                <select
                                    name="listingType"
                                    value={form.listingType}
                                    onChange={handleChange}
                                    required
                                >
                                    <option value="SELL">Sell</option>
                                    <option value="DONATE">Donate</option>
                                </select>
                            </div>
                        </div>

                        <div className="row">
                            <div className="form-group">
                                <label>Price (Rs)<span className="required-star">*</span></label>
                                <input
                                    type="text"
                                    name="price"
                                    placeholder="120"
                                    inputMode="numeric"
                                    pattern="[0-9]*"
                                    value={form.listingType === "DONATE" ? "0" : form.price}
                                    onChange={handleChange}
                                    disabled={form.listingType === "DONATE"}
                                    required={form.listingType === "SELL"}
                                />
                                {form.listingType === "DONATE" && (
                                    <span className="help-text">Donations default to Rs. 0</span>
                                )}
                            </div>

                            <div className="form-group">
                                <label>Item age (months)</label>
                                <input
                                    type="text"
                                    name="itemAge"
                                    placeholder="6"
                                    inputMode="numeric"
                                    pattern="[0-9]*"
                                    value={form.itemAge}
                                    onChange={handleChange}
                                />
                            </div>
                        </div>

                        <div className="form-group">
                            <label>Seller phone (optional)</label>
                            <input
                                type="tel"
                                name="sellerPhone"
                                placeholder="9800000000"
                                inputMode="numeric"
                                maxLength={10}
                                pattern="^(98|97|96)[0-9]{8}$"
                                title="Enter a valid 10-digit phone number"
                                value={form.sellerPhone}
                                onChange={handleChange}
                            />
                        </div>

                        <div className="form-group">
                            <label>Description<span className="required-star">*</span></label>
                            <textarea
                                name="description"
                                placeholder="Describe the product condition and details..."
                                value={form.description}
                                onChange={handleChange}
                                maxLength={1000}
                                required
                            />
                        </div>

                        {feedback && <p className="feedback">{feedback}</p>}

                        <div className="modal-footer">
                            <button
                                type="button"
                                className="btn btn-cancel"
                                onClick={onClose}
                            >
                                Cancel
                            </button>
                            <button type="submit" className="btn btn-primary" disabled={isSubmitting}>
                                {isSubmitting ? "Saving..." : "Save Product"}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </>
    );
}
