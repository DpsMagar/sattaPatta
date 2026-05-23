"use client";

import { useEffect, useState } from "react";
import { API_BASE, apiJson } from "@/src/lib/api";
import type { AboutSetup, AboutSetupRequest } from "@/src/lib/types";

const defaultAboutSetup: AboutSetup = {
    storyTitle: "",
    storyParagraphOne: "",
    storyParagraphTwo: "",
    storyParagraphThree: "",
    storyImage: null,
    missionTitle: "",
    missionParagraph: "",
    missionQuote: "",
    missionQuoteAuthor: "",
    missionImage: null,
};

const backendOrigin = API_BASE.replace(/\/api\/?$/, "");

const imageUrl = (value?: string | null) => {
    if (!value) return "";
    if (value.startsWith("http://") || value.startsWith("https://")) return value;
    if (value.startsWith("/")) return `${backendOrigin}${value}`;
    return `${backendOrigin}/images/uploads/${value}`;
};

export default function AboutSetupPage() {
    const [settings, setSettings] = useState<AboutSetup>(defaultAboutSetup);
    const [storyImageFile, setStoryImageFile] = useState<File | null>(null);
    const [missionImageFile, setMissionImageFile] = useState<File | null>(null);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);

    useEffect(() => {
        const load = async () => {
            setLoading(true);
            setError(null);
            try {
                const payload = await apiJson<AboutSetup>("/admin/setups/about");
                setSettings(payload);
            } catch (err) {
                setError(err instanceof Error ? err.message : "Unable to load about setup");
            } finally {
                setLoading(false);
            }
        };
        void load();
    }, []);

    const updateField = (key: keyof AboutSetup, value: string | null) => {
        setSettings((prev) => ({ ...prev, [key]: value }));
    };

    const handleSave = async () => {
        setSaving(true);
        setError(null);
        setSuccess(null);

        try {
            if (!settings.storyTitle.trim()) throw new Error("Story title is required.");
            if (!settings.storyParagraphOne.trim()) throw new Error("Story paragraph 1 is required.");
            if (!settings.storyParagraphTwo.trim()) throw new Error("Story paragraph 2 is required.");
            if (!settings.storyParagraphThree.trim()) throw new Error("Story paragraph 3 is required.");
            if (!settings.missionTitle.trim()) throw new Error("Mission title is required.");
            if (!settings.missionParagraph.trim()) throw new Error("Mission paragraph is required.");
            if (!settings.missionQuote.trim()) throw new Error("Quote is required.");
            if (!settings.missionQuoteAuthor.trim()) throw new Error("Quote author is required.");

            const payload: AboutSetupRequest = {
                storyTitle: settings.storyTitle.trim(),
                storyParagraphOne: settings.storyParagraphOne.trim(),
                storyParagraphTwo: settings.storyParagraphTwo.trim(),
                storyParagraphThree: settings.storyParagraphThree.trim(),
                missionTitle: settings.missionTitle.trim(),
                missionParagraph: settings.missionParagraph.trim(),
                missionQuote: settings.missionQuote.trim(),
                missionQuoteAuthor: settings.missionQuoteAuthor.trim(),
                storyImage: storyImageFile,
                missionImage: missionImageFile,
            };
            const formData = new FormData();
            formData.append("storyTitle", payload.storyTitle);
            formData.append("storyParagraphOne", payload.storyParagraphOne);
            formData.append("storyParagraphTwo", payload.storyParagraphTwo);
            formData.append("storyParagraphThree", payload.storyParagraphThree);
            formData.append("missionTitle", payload.missionTitle);
            formData.append("missionParagraph", payload.missionParagraph);
            formData.append("missionQuote", payload.missionQuote);
            formData.append("missionQuoteAuthor", payload.missionQuoteAuthor);
            if (payload.storyImage) {
                formData.append("storyImage", payload.storyImage);
            }
            if (payload.missionImage) {
                formData.append("missionImage", payload.missionImage);
            }

            const updated = await apiJson<AboutSetup>("/admin/setups/about", {
                method: "POST",
                body: formData,
            });

            setSettings(updated);
            setStoryImageFile(null);
            setMissionImageFile(null);
            setSuccess("About setup saved successfully.");
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to save about setup");
        } finally {
            setSaving(false);
        }
    };

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>About Setup</h1>
                    <p className="panel-sub">Manage the public about page story, mission, quote, and images.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn" onClick={handleSave} disabled={saving || loading}>
                        {saving ? "Saving..." : "Save About Setup"}
                    </button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}
            {success && <div className="notice-success">{success}</div>}

            <section className="form-grid">
                <article className="settings-card">
                    <h2>Story Section</h2>
                    <div className="field-row">
                        <label>Story Title<span className="required-star">*</span></label>
                        <input value={settings.storyTitle} onChange={(e) => updateField("storyTitle", e.target.value)} disabled={loading} maxLength={160} required />
                    </div>
                    <div className="field-row">
                        <label>Story Paragraph 1<span className="required-star">*</span></label>
                        <textarea value={settings.storyParagraphOne} onChange={(e) => updateField("storyParagraphOne", e.target.value)} disabled={loading} rows={4} maxLength={1200} required />
                    </div>
                    <div className="field-row">
                        <label>Story Paragraph 2<span className="required-star">*</span></label>
                        <textarea value={settings.storyParagraphTwo} onChange={(e) => updateField("storyParagraphTwo", e.target.value)} disabled={loading} rows={4} maxLength={1200} required />
                    </div>
                    <div className="field-row">
                        <label>Story Paragraph 3<span className="required-star">*</span></label>
                        <textarea value={settings.storyParagraphThree} onChange={(e) => updateField("storyParagraphThree", e.target.value)} disabled={loading} rows={4} maxLength={1200} required />
                    </div>
                    <div className="field-row">
                        <label>Story Image</label>
                        <input type="file" accept="image/*" onChange={(e) => setStoryImageFile(e.target.files?.[0] ?? null)} disabled={loading} />
                        {storyImageFile && <span className="file-note">Selected: {storyImageFile.name}</span>}
                        {settings.storyImage && <img className="landing-preview" src={imageUrl(settings.storyImage)} alt="Story preview" />}
                    </div>
                </article>

                <article className="settings-card">
                    <h2>Mission Section</h2>
                    <div className="field-row">
                        <label>Mission Title<span className="required-star">*</span></label>
                        <input value={settings.missionTitle} onChange={(e) => updateField("missionTitle", e.target.value)} disabled={loading} maxLength={160} required />
                    </div>
                    <div className="field-row">
                        <label>Mission Paragraph<span className="required-star">*</span></label>
                        <textarea value={settings.missionParagraph} onChange={(e) => updateField("missionParagraph", e.target.value)} disabled={loading} rows={5} maxLength={1600} required />
                    </div>
                    <div className="field-row">
                        <label>Quote<span className="required-star">*</span></label>
                        <textarea value={settings.missionQuote} onChange={(e) => updateField("missionQuote", e.target.value)} disabled={loading} rows={3} maxLength={600} required />
                    </div>
                    <div className="field-row">
                        <label>Quote Author<span className="required-star">*</span></label>
                        <input value={settings.missionQuoteAuthor} onChange={(e) => updateField("missionQuoteAuthor", e.target.value)} disabled={loading} maxLength={120} required />
                    </div>
                    <div className="field-row">
                        <label>Mission Image</label>
                        <input type="file" accept="image/*" onChange={(e) => setMissionImageFile(e.target.files?.[0] ?? null)} disabled={loading} />
                        {missionImageFile && <span className="file-note">Selected: {missionImageFile.name}</span>}
                        {settings.missionImage && <img className="landing-preview" src={imageUrl(settings.missionImage)} alt="Mission preview" />}
                    </div>
                </article>
            </section>
        </>
    );
}
