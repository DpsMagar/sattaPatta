"use client";

import { useEffect, useState } from "react";
import { API_BASE, apiJson } from "@/src/lib/api";
import type { HeroSetup, HeroSetupRequest } from "@/src/lib/types";

const defaultHeroSetup: HeroSetup = {
    landingImageOne: null,
    landingImageTwo: null,
    landingHeadingOne: "",
    landingSubHeadingOne: "",
    landingHeadingTwo: "",
    landingSubHeadingTwo: "",
};

const backendOrigin = API_BASE.replace(/\/api\/?$/, "");

const imageUrl = (filename?: string | null) => {
    if (!filename) return "";
    if (filename.startsWith("http://") || filename.startsWith("https://")) return filename;
    if (filename.startsWith("/")) return `${backendOrigin}${filename}`;
    return `${backendOrigin}/images/uploads/${filename}`;
};

export default function HeroSetupPage() {
    const [settings, setSettings] = useState<HeroSetup>(defaultHeroSetup);
    const [landingImageOneFile, setLandingImageOneFile] = useState<File | null>(null);
    const [landingImageTwoFile, setLandingImageTwoFile] = useState<File | null>(null);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);

    useEffect(() => {
        const load = async () => {
            setLoading(true);
            setError(null);
            try {
                const payload = await apiJson<HeroSetup>("/admin/setups/hero");
                setSettings(payload);
            } catch (err) {
                setError(err instanceof Error ? err.message : "Unable to load hero setup");
            } finally {
                setLoading(false);
            }
        };
        void load();
    }, []);

    const updateField = (key: keyof HeroSetup, value: string | null) => {
        setSettings((prev) => ({ ...prev, [key]: value }));
    };

    const handleSave = async () => {
        setSaving(true);
        setError(null);
        setSuccess(null);

        try {
            if (!settings.landingHeadingOne.trim()) throw new Error("First hero heading is required.");
            if (!settings.landingSubHeadingOne.trim()) throw new Error("First hero subheading is required.");
            if (!settings.landingHeadingTwo.trim()) throw new Error("Second hero heading is required.");
            if (!settings.landingSubHeadingTwo.trim()) throw new Error("Second hero subheading is required.");

            const payload: HeroSetupRequest = {
                landingHeadingOne: settings.landingHeadingOne.trim(),
                landingSubHeadingOne: settings.landingSubHeadingOne.trim(),
                landingHeadingTwo: settings.landingHeadingTwo.trim(),
                landingSubHeadingTwo: settings.landingSubHeadingTwo.trim(),
                landingImageOne: landingImageOneFile,
                landingImageTwo: landingImageTwoFile,
            };
            const formData = new FormData();
            formData.append("landingHeadingOne", payload.landingHeadingOne);
            formData.append("landingSubHeadingOne", payload.landingSubHeadingOne);
            formData.append("landingHeadingTwo", payload.landingHeadingTwo);
            formData.append("landingSubHeadingTwo", payload.landingSubHeadingTwo);
            if (payload.landingImageOne) {
                formData.append("landingImageOne", payload.landingImageOne);
            }
            if (payload.landingImageTwo) {
                formData.append("landingImageTwo", payload.landingImageTwo);
            }

            const updatedSettings = await apiJson<HeroSetup>("/admin/setups/hero", {
                method: "POST",
                body: formData,
            });
            setLandingImageOneFile(null);
            setLandingImageTwoFile(null);

            setSettings(updatedSettings);
            setSuccess("Hero setup saved successfully.");
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to save hero setup");
        } finally {
            setSaving(false);
        }
    };

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Hero Setup</h1>
                    <p className="panel-sub">Manage landing hero headings, subheadings, and two hero images.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn" onClick={handleSave} disabled={saving || loading}>
                        {saving ? "Saving..." : "Save Hero Setup"}
                    </button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}
            {success && <div className="notice-success">{success}</div>}

            <section className="form-grid">
                <article className="settings-card">
                    <h2>Hero Text Content</h2>
                    <div className="field-row">
                        <label>Heading 1<span className="required-star">*</span></label>
                        <input
                            value={settings.landingHeadingOne}
                            onChange={(e) => updateField("landingHeadingOne", e.target.value)}
                            disabled={loading}
                            maxLength={120}
                            required
                        />
                    </div>
                    <div className="field-row">
                        <label>Sub Heading 1<span className="required-star">*</span></label>
                        <input
                            value={settings.landingSubHeadingOne}
                            onChange={(e) => updateField("landingSubHeadingOne", e.target.value)}
                            disabled={loading}
                            maxLength={180}
                            required
                        />
                    </div>
                    <div className="field-row">
                        <label>Heading 2<span className="required-star">*</span></label>
                        <input
                            value={settings.landingHeadingTwo}
                            onChange={(e) => updateField("landingHeadingTwo", e.target.value)}
                            disabled={loading}
                            maxLength={120}
                            required
                        />
                    </div>
                    <div className="field-row">
                        <label>Sub Heading 2<span className="required-star">*</span></label>
                        <input
                            value={settings.landingSubHeadingTwo}
                            onChange={(e) => updateField("landingSubHeadingTwo", e.target.value)}
                            disabled={loading}
                            maxLength={180}
                            required
                        />
                    </div>
                </article>

                <article className="settings-card">
                    <h2>Hero Images</h2>
                    <div className="field-row">
                        <label>Landing Image 1</label>
                        <input
                            type="file"
                            accept="image/*"
                            onChange={(e) => setLandingImageOneFile(e.target.files?.[0] ?? null)}
                            disabled={loading}
                        />
                        {landingImageOneFile && <span className="file-note">Selected: {landingImageOneFile.name}</span>}
                        {settings.landingImageOne && (
                            <img className="landing-preview" src={imageUrl(settings.landingImageOne)} alt="Landing 1 preview" />
                        )}
                        {!settings.landingImageOne && !landingImageOneFile && (
                            <div className="landing-placeholder">No image selected. Recommended: 1600 x 700</div>
                        )}
                    </div>
                    <div className="field-row">
                        <label>Landing Image 2</label>
                        <input
                            type="file"
                            accept="image/*"
                            onChange={(e) => setLandingImageTwoFile(e.target.files?.[0] ?? null)}
                            disabled={loading}
                        />
                        {landingImageTwoFile && <span className="file-note">Selected: {landingImageTwoFile.name}</span>}
                        {settings.landingImageTwo && (
                            <img className="landing-preview" src={imageUrl(settings.landingImageTwo)} alt="Landing 2 preview" />
                        )}
                        {!settings.landingImageTwo && !landingImageTwoFile && (
                            <div className="landing-placeholder">No image selected. Recommended: 1600 x 700</div>
                        )}
                    </div>
                </article>
            </section>
        </>
    );
}
