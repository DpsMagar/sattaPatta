"use client";

import { useEffect, useState } from "react";
import { API_BASE, apiJson } from "@/src/lib/api";
import type { BlogSetup } from "@/src/lib/types";

const defaultBlogSetup: BlogSetup = {
    blogPostOneTitle: "",
    blogPostOneExcerpt: "",
    blogPostOneCategory: "",
    blogPostOneAuthor: "",
    blogPostOneDate: "",
    blogPostOneComments: "",
    blogPostOneImage: null,
    blogPostTwoTitle: "",
    blogPostTwoExcerpt: "",
    blogPostTwoCategory: "",
    blogPostTwoAuthor: "",
    blogPostTwoDate: "",
    blogPostTwoComments: "",
    blogPostTwoImage: null,
    blogPostThreeTitle: "",
    blogPostThreeExcerpt: "",
    blogPostThreeCategory: "",
    blogPostThreeAuthor: "",
    blogPostThreeDate: "",
    blogPostThreeComments: "",
    blogPostThreeImage: null,
    blogCategories: "",
    blogTags: "",
};

const backendOrigin = API_BASE.replace(/\/api\/?$/, "");

const imageUrl = (value?: string | null) => {
    if (!value) return "";
    if (value.startsWith("http://") || value.startsWith("https://")) return value;
    if (value.startsWith("/")) return `${backendOrigin}${value}`;
    return `${backendOrigin}/images/uploads/${value}`;
};

export default function BlogSetupPage() {
    const [settings, setSettings] = useState<BlogSetup>(defaultBlogSetup);
    const [postOneImageFile, setPostOneImageFile] = useState<File | null>(null);
    const [postTwoImageFile, setPostTwoImageFile] = useState<File | null>(null);
    const [postThreeImageFile, setPostThreeImageFile] = useState<File | null>(null);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);

    useEffect(() => {
        const load = async () => {
            setLoading(true);
            setError(null);
            try {
                const payload = await apiJson<BlogSetup>("/admin/setups/blog");
                setSettings(payload);
            } catch (err) {
                setError(err instanceof Error ? err.message : "Unable to load blog setup");
            } finally {
                setLoading(false);
            }
        };
        void load();
    }, []);

    const updateField = (key: keyof BlogSetup, value: string | null) => {
        setSettings((prev) => ({ ...prev, [key]: value }));
    };

    const handleSave = async () => {
        setSaving(true);
        setError(null);
        setSuccess(null);

        try {
            const updated = await apiJson<BlogSetup>("/admin/setups/blog", {
                method: "POST",
                body: JSON.stringify({
                    blogPostOneTitle: settings.blogPostOneTitle,
                    blogPostOneExcerpt: settings.blogPostOneExcerpt,
                    blogPostOneCategory: settings.blogPostOneCategory,
                    blogPostOneAuthor: settings.blogPostOneAuthor,
                    blogPostOneDate: settings.blogPostOneDate,
                    blogPostOneComments: settings.blogPostOneComments,
                    blogPostTwoTitle: settings.blogPostTwoTitle,
                    blogPostTwoExcerpt: settings.blogPostTwoExcerpt,
                    blogPostTwoCategory: settings.blogPostTwoCategory,
                    blogPostTwoAuthor: settings.blogPostTwoAuthor,
                    blogPostTwoDate: settings.blogPostTwoDate,
                    blogPostTwoComments: settings.blogPostTwoComments,
                    blogPostThreeTitle: settings.blogPostThreeTitle,
                    blogPostThreeExcerpt: settings.blogPostThreeExcerpt,
                    blogPostThreeCategory: settings.blogPostThreeCategory,
                    blogPostThreeAuthor: settings.blogPostThreeAuthor,
                    blogPostThreeDate: settings.blogPostThreeDate,
                    blogPostThreeComments: settings.blogPostThreeComments,
                    blogCategories: settings.blogCategories,
                    blogTags: settings.blogTags,
                }),
            });

            let nextSettings = updated;

            if (postOneImageFile) {
                const imageOneForm = new FormData();
                imageOneForm.append("image", postOneImageFile);
                nextSettings = await apiJson<BlogSetup>("/admin/setups/blog/images/1", {
                    method: "POST",
                    body: imageOneForm,
                });
            }
            if (postTwoImageFile) {
                const imageTwoForm = new FormData();
                imageTwoForm.append("image", postTwoImageFile);
                nextSettings = await apiJson<BlogSetup>("/admin/setups/blog/images/2", {
                    method: "POST",
                    body: imageTwoForm,
                });
            }
            if (postThreeImageFile) {
                const imageThreeForm = new FormData();
                imageThreeForm.append("image", postThreeImageFile);
                nextSettings = await apiJson<BlogSetup>("/admin/setups/blog/images/3", {
                    method: "POST",
                    body: imageThreeForm,
                });
            }

            setSettings(nextSettings);
            setPostOneImageFile(null);
            setPostTwoImageFile(null);
            setPostThreeImageFile(null);
            setSuccess("Blog setup saved successfully.");
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to save blog setup");
        } finally {
            setSaving(false);
        }
    };

    const renderPostEditor = (
        label: string,
        titleKey: keyof BlogSetup,
        excerptKey: keyof BlogSetup,
        categoryKey: keyof BlogSetup,
        authorKey: keyof BlogSetup,
        dateKey: keyof BlogSetup,
        commentsKey: keyof BlogSetup,
        imageKey: keyof BlogSetup,
        imageFile: File | null,
        setImageFile: (file: File | null) => void,
    ) => (
        <article className="settings-card">
            <h2>{label}</h2>
            <div className="field-row">
                <label>Title</label>
                <input value={String(settings[titleKey] ?? "")} onChange={(e) => updateField(titleKey, e.target.value)} disabled={loading} />
            </div>
            <div className="field-row">
                <label>Excerpt</label>
                <textarea value={String(settings[excerptKey] ?? "")} onChange={(e) => updateField(excerptKey, e.target.value)} disabled={loading} rows={4} />
            </div>
            <div className="field-row">
                <label>Category</label>
                <input value={String(settings[categoryKey] ?? "")} onChange={(e) => updateField(categoryKey, e.target.value)} disabled={loading} />
            </div>
            <div className="field-row">
                <label>Author</label>
                <input value={String(settings[authorKey] ?? "")} onChange={(e) => updateField(authorKey, e.target.value)} disabled={loading} />
            </div>
            <div className="field-row">
                <label>Date</label>
                <input value={String(settings[dateKey] ?? "")} onChange={(e) => updateField(dateKey, e.target.value)} disabled={loading} />
            </div>
            <div className="field-row">
                <label>Comments Label</label>
                <input value={String(settings[commentsKey] ?? "")} onChange={(e) => updateField(commentsKey, e.target.value)} disabled={loading} />
            </div>
            <div className="field-row">
                <label>Image</label>
                <input type="file" accept="image/*" onChange={(e) => setImageFile(e.target.files?.[0] ?? null)} disabled={loading} />
                {imageFile && <span className="file-note">Selected: {imageFile.name}</span>}
                {settings[imageKey] && (
                    <img className="landing-preview" src={imageUrl(String(settings[imageKey]))} alt={`${label} preview`} />
                )}
                {!settings[imageKey] && !imageFile && <div className="landing-placeholder">No image selected.</div>}
            </div>
        </article>
    );

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Blog Setup</h1>
                    <p className="panel-sub">Manage three blog stories, sidebar categories, and thrift-focused tags for the public blog page.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn" onClick={handleSave} disabled={saving || loading}>
                        {saving ? "Saving..." : "Save Blog Setup"}
                    </button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}
            {success && <div className="notice-success">{success}</div>}

            <section className="form-grid">
                {renderPostEditor(
                    "Blog Post 1",
                    "blogPostOneTitle",
                    "blogPostOneExcerpt",
                    "blogPostOneCategory",
                    "blogPostOneAuthor",
                    "blogPostOneDate",
                    "blogPostOneComments",
                    "blogPostOneImage",
                    postOneImageFile,
                    setPostOneImageFile,
                )}
                {renderPostEditor(
                    "Blog Post 2",
                    "blogPostTwoTitle",
                    "blogPostTwoExcerpt",
                    "blogPostTwoCategory",
                    "blogPostTwoAuthor",
                    "blogPostTwoDate",
                    "blogPostTwoComments",
                    "blogPostTwoImage",
                    postTwoImageFile,
                    setPostTwoImageFile,
                )}
                {renderPostEditor(
                    "Blog Post 3",
                    "blogPostThreeTitle",
                    "blogPostThreeExcerpt",
                    "blogPostThreeCategory",
                    "blogPostThreeAuthor",
                    "blogPostThreeDate",
                    "blogPostThreeComments",
                    "blogPostThreeImage",
                    postThreeImageFile,
                    setPostThreeImageFile,
                )}
                <article className="settings-card">
                    <h2>Sidebar Content</h2>
                    <div className="field-row">
                        <label>Categories</label>
                        <textarea
                            value={settings.blogCategories}
                            onChange={(e) => updateField("blogCategories", e.target.value)}
                            disabled={loading}
                            rows={3}
                        />
                        <span className="file-note">Use comma-separated values.</span>
                    </div>
                    <div className="field-row">
                        <label>Tags</label>
                        <textarea
                            value={settings.blogTags}
                            onChange={(e) => updateField("blogTags", e.target.value)}
                            disabled={loading}
                            rows={3}
                        />
                        <span className="file-note">Use comma-separated values.</span>
                    </div>
                </article>
            </section>
        </>
    );
}
