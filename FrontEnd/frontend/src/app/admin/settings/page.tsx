"use client";

import { useEffect, useState } from "react";
import { apiJson } from "@/src/lib/api";
import type { AdminSettings } from "@/src/lib/types";

const defaultSettings: AdminSettings = {
    platformName: "",
    supportEmail: "",
    maintenanceMode: false,
    tokenPrice: 0,
    tokensPerListing: 0,
    boostCost: 0,
    enableEsewa: false,
    enableKhalti: false,
    enableBankTransfer: false,
    defaultTimezone: "Asia/Kathmandu",
    contactPhonePrimary: "",
    contactPhoneSecondary: "",
    contactAddress: "",
    facebookUrl: "",
    instagramUrl: "",
    tiktokUrl: "",
};

const onlyDigits = (value: string, maxLength?: number) => {
    const digits = value.replace(/\D/g, "");
    return maxLength ? digits.slice(0, maxLength) : digits;
};

export default function SettingsPage() {
    const [settings, setSettings] = useState<AdminSettings>(defaultSettings);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);

    useEffect(() => {
        const load = async () => {
            setLoading(true);
            setError(null);
            try {
                const payload = await apiJson<AdminSettings>("/admin/settings");
                setSettings(payload);
            } catch (err) {
                setError(err instanceof Error ? err.message : "Unable to load settings");
            } finally {
                setLoading(false);
            }
        };
        void load();
    }, []);

    const updateField = (key: keyof AdminSettings, value: string | number | boolean) => {
        setSettings((prev) => ({ ...prev, [key]: value }));
    };

    const handleSave = async () => {
        setSaving(true);
        setError(null);
        setSuccess(null);
        try {
            if (!settings.platformName.trim()) throw new Error("Platform name is required.");
            if (!settings.supportEmail.trim()) throw new Error("Support email is required.");
            if (settings.contactPhonePrimary && !/^(98|97|96)\d{8}$/.test(settings.contactPhonePrimary)) {
                throw new Error("Enter a valid primary contact phone number.");
            }
            if (settings.contactPhoneSecondary && !/^(98|97|96)\d{8}$/.test(settings.contactPhoneSecondary)) {
                throw new Error("Enter a valid secondary contact phone number.");
            }

            const payload = await apiJson<AdminSettings>("/admin/settings", {
                method: "PUT",
                body: JSON.stringify(settings),
            });
            setSettings(payload);
            setSuccess("Settings saved successfully.");
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to save settings");
        } finally {
            setSaving(false);
        }
    };

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>System Settings</h1>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn" onClick={handleSave} disabled={saving || loading}>
                        {saving ? "Saving..." : "Save Settings"}
                    </button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}
            {success && <div className="notice-success">{success}</div>}

            <section className="form-grid">
                <article className="settings-card">
                    <h2>Platform Settings</h2>
                    <div className="field-row">
                        <label>Platform Name<span className="required-star">*</span></label>
                        <input
                            value={settings.platformName}
                            maxLength={120}
                            required
                            onChange={(e) => updateField("platformName", e.target.value)}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>Support Email<span className="required-star">*</span></label>
                        <input
                            type="email"
                            value={settings.supportEmail}
                            maxLength={120}
                            required
                            onChange={(e) => updateField("supportEmail", e.target.value)}
                            disabled={loading}
                        />
                    </div>
                    <div className="switch-row">
                        <span>Maintenance Mode</span>
                        <input
                            type="checkbox"
                            checked={settings.maintenanceMode}
                            onChange={(e) => updateField("maintenanceMode", e.target.checked)}
                            disabled={loading}
                        />
                    </div>
                </article>

                <article className="settings-card">
                    <h2>Token Settings</h2>
                    <div className="field-row">
                        <label>Token Price (Rs.)<span className="required-star">*</span></label>
                        <input
                            type="text"
                            inputMode="numeric"
                            pattern="[0-9]*"
                            value={settings.tokenPrice}
                            required
                            onChange={(e) => updateField("tokenPrice", Number(onlyDigits(e.target.value) || 0))}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>Tokens Per Listing<span className="required-star">*</span></label>
                        <input
                            type="text"
                            inputMode="numeric"
                            pattern="[0-9]*"
                            value={settings.tokensPerListing}
                            required
                            onChange={(e) => updateField("tokensPerListing", Number(onlyDigits(e.target.value) || 0))}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>Boost Cost (Tokens)<span className="required-star">*</span></label>
                        <input
                            type="text"
                            inputMode="numeric"
                            pattern="[0-9]*"
                            value={settings.boostCost}
                            required
                            onChange={(e) => updateField("boostCost", Number(onlyDigits(e.target.value) || 0))}
                            disabled={loading}
                        />
                    </div>
                </article>

                <article className="settings-card">
                    <h2>Payment Gateways</h2>
                    <div className="switch-row">
                        <span>Enable ESEWA</span>
                        <input
                            type="checkbox"
                            checked={settings.enableEsewa}
                            onChange={(e) => updateField("enableEsewa", e.target.checked)}
                            disabled={loading}
                        />
                    </div>
                    <div className="switch-row">
                        <span>Enable Khalti</span>
                        <input
                            type="checkbox"
                            checked={settings.enableKhalti}
                            onChange={(e) => updateField("enableKhalti", e.target.checked)}
                            disabled={loading}
                        />
                    </div>
                    <div className="switch-row">
                        <span>Enable Bank Transfer</span>
                        <input
                            type="checkbox"
                            checked={settings.enableBankTransfer}
                            onChange={(e) => updateField("enableBankTransfer", e.target.checked)}
                            disabled={loading}
                        />
                    </div>
                </article>

                <article className="settings-card">
                    <h2>Footer Contact</h2>
                    <div className="field-row">
                        <label>Default Timezone<span className="required-star">*</span></label>
                        <select
                            value={settings.defaultTimezone}
                            onChange={(e) => updateField("defaultTimezone", e.target.value)}
                            disabled={loading}
                            required
                        >
                            <option value="Asia/Kathmandu">Asia/Kathmandu</option>
                            <option value="Asia/Kolkata">Asia/Kolkata</option>
                            <option value="UTC">UTC</option>
                        </select>
                    </div>
                    <div className="field-row">
                        <label>Primary Contact Number</label>
                        <input
                            type="tel"
                            inputMode="numeric"
                            maxLength={10}
                            pattern="^(98|97|96)[0-9]{8}$"
                            title="Enter a valid 10-digit phone number"
                            value={settings.contactPhonePrimary}
                            onChange={(e) => updateField("contactPhonePrimary", onlyDigits(e.target.value, 10))}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>Secondary Contact Number</label>
                        <input
                            type="tel"
                            inputMode="numeric"
                            maxLength={10}
                            pattern="^(98|97|96)[0-9]{8}$"
                            title="Enter a valid 10-digit phone number"
                            value={settings.contactPhoneSecondary}
                            onChange={(e) => updateField("contactPhoneSecondary", onlyDigits(e.target.value, 10))}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>Address</label>
                        <textarea
                            value={settings.contactAddress}
                            maxLength={500}
                            onChange={(e) => updateField("contactAddress", e.target.value)}
                            disabled={loading}
                            rows={4}
                        />
                    </div>
                </article>

                <article className="settings-card">
                    <h2>Social Links</h2>
                    <div className="field-row">
                        <label>Facebook URL</label>
                        <input
                            type="url"
                            value={settings.facebookUrl}
                            onChange={(e) => updateField("facebookUrl", e.target.value)}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>Instagram URL</label>
                        <input
                            type="url"
                            value={settings.instagramUrl}
                            onChange={(e) => updateField("instagramUrl", e.target.value)}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>TikTok URL</label>
                        <input
                            type="url"
                            value={settings.tiktokUrl}
                            onChange={(e) => updateField("tiktokUrl", e.target.value)}
                            disabled={loading}
                        />
                    </div>
                </article>
            </section>
        </>
    );
}
