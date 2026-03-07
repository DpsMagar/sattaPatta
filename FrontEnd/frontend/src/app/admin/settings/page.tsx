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
    logRetentionDays: 0,
    emailErrorAlerts: false,
    landingImageOne: null,
    landingImageTwo: null,
    landingHeadingOne: "",
    landingSubHeadingOne: "",
    landingHeadingTwo: "",
    landingSubHeadingTwo: "",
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

    const updateField = (key: keyof AdminSettings, value: string | number | boolean | null) => {
        setSettings((prev) => ({ ...prev, [key]: value }));
    };

    const handleSave = async () => {
        setSaving(true);
        setError(null);
        setSuccess(null);
        try {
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
                    <p className="panel-sub">Control platform identity, token rules, and gateway availability.</p>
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
                        <label>Platform Name</label>
                        <input
                            value={settings.platformName}
                            onChange={(e) => updateField("platformName", e.target.value)}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>Support Email</label>
                        <input
                            value={settings.supportEmail}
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
                        <label>Token Price (Rs.)</label>
                        <input
                            type="number"
                            min={0}
                            value={settings.tokenPrice}
                            onChange={(e) => updateField("tokenPrice", Number(e.target.value))}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>Tokens Per Listing</label>
                        <input
                            type="number"
                            min={0}
                            value={settings.tokensPerListing}
                            onChange={(e) => updateField("tokensPerListing", Number(e.target.value))}
                            disabled={loading}
                        />
                    </div>
                    <div className="field-row">
                        <label>Boost Cost (Tokens)</label>
                        <input
                            type="number"
                            min={0}
                            value={settings.boostCost}
                            onChange={(e) => updateField("boostCost", Number(e.target.value))}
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
                    <h2>Audit Controls</h2>
                    <div className="field-row">
                        <label>Default Timezone</label>
                        <select
                            value={settings.defaultTimezone}
                            onChange={(e) => updateField("defaultTimezone", e.target.value)}
                            disabled={loading}
                        >
                            <option value="Asia/Kathmandu">Asia/Kathmandu</option>
                            <option value="Asia/Kolkata">Asia/Kolkata</option>
                            <option value="UTC">UTC</option>
                        </select>
                    </div>
                    <div className="field-row">
                        <label>Log Retention (days)</label>
                        <input
                            type="number"
                            min={0}
                            value={settings.logRetentionDays}
                            onChange={(e) => updateField("logRetentionDays", Number(e.target.value))}
                            disabled={loading}
                        />
                    </div>
                    <div className="switch-row">
                        <span>Email Error Alerts</span>
                        <input
                            type="checkbox"
                            checked={settings.emailErrorAlerts}
                            onChange={(e) => updateField("emailErrorAlerts", e.target.checked)}
                            disabled={loading}
                        />
                    </div>
                </article>
            </section>
        </>
    );
}
