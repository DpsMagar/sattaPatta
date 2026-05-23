"use client";

import { useEffect, useState } from "react";
import { API_BASE, apiJson } from "@/src/lib/api";
import type { HeroSetupTwo, HeroSetupTwoItem, HeroSetupTwoRequest } from "@/src/lib/types";

const defaultHeroSetupTwo: HeroSetupTwo = {
    items: [],
};

const backendOrigin = API_BASE.replace(/\/api\/?$/, "");

const imageUrl = (value?: string | null) => {
    if (!value) return "";
    if (value.startsWith("http://") || value.startsWith("https://")) return value;
    if (value.startsWith("/")) return `${backendOrigin}${value}`;
    return `${backendOrigin}/images/uploads/${value}`;
};

export default function HeroSetupTwoPage() {
    const [settings, setSettings] = useState<HeroSetupTwo>(defaultHeroSetupTwo);
    const [files, setFiles] = useState<Record<number, File | null>>({});
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);

    useEffect(() => {
        const load = async () => {
            setLoading(true);
            setError(null);
            try {
                const payload = await apiJson<HeroSetupTwo>("/admin/setups/hero-2");
                setSettings(payload);
            } catch (err) {
                setError(err instanceof Error ? err.message : "Unable to load hero setup 2");
            } finally {
                setLoading(false);
            }
        };
        void load();
    }, []);

    const updateItem = (id: number, key: "header" | "subHeader", value: string) => {
        setSettings((prev) => ({
            ...prev,
            items: prev.items.map((item) => (item.id === id ? { ...item, [key]: value } : item)),
        }));
    };

    const handleSave = async () => {
        setSaving(true);
        setError(null);
        setSuccess(null);

        try {
            const incompleteItem = settings.items.find((item) => !item.header.trim() || !item.subHeader.trim());
            if (incompleteItem) {
                throw new Error(`Header and sub header are required for card ${incompleteItem.displayOrder}.`);
            }

            const payload: HeroSetupTwoRequest = {
                items: settings.items.map((item) => ({
                    id: item.id,
                    displayOrder: item.displayOrder,
                    header: item.header.trim(),
                    subHeader: item.subHeader.trim(),
                })),
            };

            const formData = new FormData();
            formData.append("payload", JSON.stringify(payload));
            settings.items.forEach((item) => {
                const file = files[item.displayOrder];
                if (file) {
                    formData.append(`image_${item.displayOrder}`, file);
                }
            });

            const updated = await apiJson<HeroSetupTwo>("/admin/setups/hero-2", {
                method: "POST",
                body: formData,
            });

            setSettings(updated);
            setFiles({});
            setSuccess("Hero setup 2 saved successfully.");
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to save hero setup 2");
        } finally {
            setSaving(false);
        }
    };

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Hero Setup 2</h1>
                    <p className="panel-sub">Manage the three category cards shown below the homepage slider.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn" onClick={handleSave} disabled={saving || loading}>
                        {saving ? "Saving..." : "Save Hero Setup 2"}
                    </button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}
            {success && <div className="notice-success">{success}</div>}

            <section className="form-grid">
                {settings.items.map((item: HeroSetupTwoItem) => (
                    <article className="settings-card" key={item.id}>
                        <h2>Card {item.displayOrder}</h2>
                        <div className="field-row">
                            <label>Header<span className="required-star">*</span></label>
                            <input
                                value={item.header}
                                onChange={(e) => updateItem(item.id, "header", e.target.value)}
                                disabled={loading}
                                maxLength={120}
                                required
                            />
                        </div>
                        <div className="field-row">
                            <label>Sub Header<span className="required-star">*</span></label>
                            <input
                                value={item.subHeader}
                                onChange={(e) => updateItem(item.id, "subHeader", e.target.value)}
                                disabled={loading}
                                maxLength={180}
                                required
                            />
                        </div>
                        <div className="field-row">
                            <label>Image</label>
                            <input
                                type="file"
                                accept="image/*"
                                onChange={(e) => setFiles((prev) => ({ ...prev, [item.displayOrder]: e.target.files?.[0] ?? null }))}
                                disabled={loading}
                            />
                            {files[item.displayOrder] && <span className="file-note">Selected: {files[item.displayOrder]?.name}</span>}
                            {item.image && <img className="landing-preview" src={imageUrl(item.image)} alt={`${item.header} preview`} />}
                            {!item.image && !files[item.displayOrder] && (
                                <div className="landing-placeholder">No image selected. Recommended: 700 x 500</div>
                            )}
                        </div>
                    </article>
                ))}
            </section>
        </>
    );
}
