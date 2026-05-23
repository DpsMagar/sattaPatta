"use client";

import { useEffect, useState } from "react";
import { API_BASE, apiJson } from "@/src/lib/api";
import type { BlogPostItem, BlogPostsResponse } from "@/src/lib/types";

type EditableBlogPost = BlogPostItem & {
    localKey: string;
    imageFile: File | null;
};

const backendOrigin = API_BASE.replace(/\/api\/?$/, "");

const imageUrl = (value?: string | null) => {
    if (!value) return "";
    if (value.startsWith("http://") || value.startsWith("https://")) return value;
    if (value.startsWith("/")) return `${backendOrigin}${value}`;
    return `${backendOrigin}/images/uploads/${value}`;
};

const createEmptyPost = (): EditableBlogPost => ({
    localKey: crypto.randomUUID(),
    id: null,
    title: "",
    excerpt: "",
    category: "",
    author: "",
    publishDate: "",
    commentsLabel: "",
    image: null,
    detailParagraphOne: "",
    detailQuote: "",
    detailParagraphTwo: "",
    detailParagraphThree: "",
    tags: "",
    displayOrder: null,
    imageFile: null,
});

const toEditablePosts = (payload: BlogPostsResponse): EditableBlogPost[] =>
    payload.posts.map((post) => ({
        ...post,
        localKey: crypto.randomUUID(),
        imageFile: null,
    }));

export default function BlogSetupPage() {
    const [posts, setPosts] = useState<EditableBlogPost[]>([]);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);

    useEffect(() => {
        const load = async () => {
            setLoading(true);
            setError(null);
            try {
                const payload = await apiJson<BlogPostsResponse>("/admin/setups/blog");
                setPosts(toEditablePosts(payload));
            } catch (err) {
                setError(err instanceof Error ? err.message : "Unable to load blog posts");
            } finally {
                setLoading(false);
            }
        };
        void load();
    }, []);

    const updatePost = (localKey: string, patch: Partial<EditableBlogPost>) => {
        setPosts((current) =>
            current.map((post) => (post.localKey === localKey ? { ...post, ...patch } : post))
        );
    };

    const addPost = () => {
        setPosts((current) => [...current, createEmptyPost()]);
    };

    const removePost = (localKey: string) => {
        setPosts((current) => current.filter((post) => post.localKey !== localKey));
    };

    const movePost = (localKey: string, direction: -1 | 1) => {
        setPosts((current) => {
            const index = current.findIndex((post) => post.localKey === localKey);
            const targetIndex = index + direction;
            if (index < 0 || targetIndex < 0 || targetIndex >= current.length) {
                return current;
            }
            const next = [...current];
            [next[index], next[targetIndex]] = [next[targetIndex], next[index]];
            return next;
        });
    };

    const handleSave = async () => {
        setSaving(true);
        setError(null);
        setSuccess(null);

        try {
            const incompletePost = posts.find((post) =>
                !post.title.trim() ||
                !post.excerpt.trim() ||
                !post.category.trim() ||
                !post.author.trim() ||
                !post.publishDate.trim() ||
                !post.commentsLabel.trim() ||
                !post.detailParagraphOne.trim() ||
                !post.detailQuote.trim() ||
                !post.detailParagraphTwo.trim() ||
                !post.detailParagraphThree.trim() ||
                !post.tags.trim()
            );
            if (incompletePost) {
                throw new Error(`All required fields must be filled for "${incompletePost.title || "new post"}".`);
            }

            const orderedPosts = posts.map((post) => ({
                localKey: post.localKey,
                id: post.id,
                title: post.title.trim(),
                excerpt: post.excerpt.trim(),
                category: post.category.trim(),
                author: post.author.trim(),
                publishDate: post.publishDate.trim(),
                commentsLabel: post.commentsLabel.trim(),
                detailParagraphOne: post.detailParagraphOne.trim(),
                detailQuote: post.detailQuote.trim(),
                detailParagraphTwo: post.detailParagraphTwo.trim(),
                detailParagraphThree: post.detailParagraphThree.trim(),
                tags: post.tags.trim(),
                imageFile: post.imageFile,
            }));

            let response = await apiJson<BlogPostsResponse>("/admin/setups/blog", {
                method: "POST",
                body: JSON.stringify({
                    posts: orderedPosts.map((post) => ({
                        id: post.id,
                        title: post.title,
                        excerpt: post.excerpt,
                        category: post.category,
                        author: post.author,
                        publishDate: post.publishDate,
                        commentsLabel: post.commentsLabel,
                        detailParagraphOne: post.detailParagraphOne,
                        detailQuote: post.detailQuote,
                        detailParagraphTwo: post.detailParagraphTwo,
                        detailParagraphThree: post.detailParagraphThree,
                        tags: post.tags,
                    })),
                }),
            });

            const savedPosts = response.posts;
            for (let index = 0; index < orderedPosts.length; index++) {
                const pendingImage = orderedPosts[index].imageFile;
                const savedPost = savedPosts[index];
                if (!pendingImage || !savedPost?.id) {
                    continue;
                }

                const formData = new FormData();
                formData.append("image", pendingImage);
                response = await apiJson<BlogPostsResponse>(`/admin/setups/blog/images/${savedPost.id}`, {
                    method: "POST",
                    body: formData,
                });
            }

            setPosts(toEditablePosts(response));
            setSuccess("Blog posts saved successfully.");
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to save blog posts");
        } finally {
            setSaving(false);
        }
    };

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Blog Setup</h1>
                    <p className="panel-sub">Manage blog posts as a real ordered list backed by the database.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn" onClick={addPost} disabled={saving || loading}>
                        Add Post
                    </button>
                    <button className="ops-btn" onClick={handleSave} disabled={saving || loading}>
                        {saving ? "Saving..." : "Save Blog Posts"}
                    </button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}
            {success && <div className="notice-success">{success}</div>}

            <section className="form-grid">
                {posts.length === 0 && !loading && (
                    <article className="settings-card">
                        <h2>No Posts Yet</h2>
                        <p className="panel-sub">Add a post to populate the public blog pages.</p>
                    </article>
                )}

                {posts.map((post, index) => (
                    <article className="settings-card" key={post.localKey}>
                        <div className="panel-head">
                            <div>
                                <h2>Post {index + 1}</h2>
                                <p className="panel-sub">Order on the page follows this list.</p>
                            </div>
                            <div className="panel-tools">
                                <button className="ops-btn" onClick={() => movePost(post.localKey, -1)} disabled={index === 0 || saving || loading}>
                                    Move Up
                                </button>
                                <button className="ops-btn" onClick={() => movePost(post.localKey, 1)} disabled={index === posts.length - 1 || saving || loading}>
                                    Move Down
                                </button>
                                <button className="ops-btn" onClick={() => removePost(post.localKey)} disabled={saving || loading}>
                                    Remove
                                </button>
                            </div>
                        </div>

                        <div className="field-row">
                            <label>Title<span className="required-star">*</span></label>
                            <input value={post.title} onChange={(e) => updatePost(post.localKey, { title: e.target.value })} disabled={loading} maxLength={160} required />
                        </div>
                        <div className="field-row">
                            <label>Excerpt<span className="required-star">*</span></label>
                            <textarea value={post.excerpt} onChange={(e) => updatePost(post.localKey, { excerpt: e.target.value })} disabled={loading} rows={4} maxLength={600} required />
                        </div>
                        <div className="field-row">
                            <label>Category<span className="required-star">*</span></label>
                            <input value={post.category} onChange={(e) => updatePost(post.localKey, { category: e.target.value })} disabled={loading} maxLength={80} required />
                        </div>
                        <div className="field-row">
                            <label>Author<span className="required-star">*</span></label>
                            <input value={post.author} onChange={(e) => updatePost(post.localKey, { author: e.target.value })} disabled={loading} maxLength={80} required />
                        </div>
                        <div className="field-row">
                            <label>Publish Date<span className="required-star">*</span></label>
                            <input value={post.publishDate} onChange={(e) => updatePost(post.localKey, { publishDate: e.target.value })} disabled={loading} maxLength={40} required />
                        </div>
                        <div className="field-row">
                            <label>Comments Label<span className="required-star">*</span></label>
                            <input value={post.commentsLabel} onChange={(e) => updatePost(post.localKey, { commentsLabel: e.target.value })} disabled={loading} maxLength={40} required />
                        </div>
                        <div className="field-row">
                            <label>Tags<span className="required-star">*</span></label>
                            <textarea value={post.tags} onChange={(e) => updatePost(post.localKey, { tags: e.target.value })} disabled={loading} rows={2} maxLength={240} required />
                            <span className="file-note">Use comma-separated tags.</span>
                        </div>
                        <div className="field-row">
                            <label>Detail Paragraph 1<span className="required-star">*</span></label>
                            <textarea value={post.detailParagraphOne} onChange={(e) => updatePost(post.localKey, { detailParagraphOne: e.target.value })} disabled={loading} rows={4} maxLength={1600} required />
                        </div>
                        <div className="field-row">
                            <label>Detail Quote<span className="required-star">*</span></label>
                            <textarea value={post.detailQuote} onChange={(e) => updatePost(post.localKey, { detailQuote: e.target.value })} disabled={loading} rows={3} maxLength={600} required />
                        </div>
                        <div className="field-row">
                            <label>Detail Paragraph 2<span className="required-star">*</span></label>
                            <textarea value={post.detailParagraphTwo} onChange={(e) => updatePost(post.localKey, { detailParagraphTwo: e.target.value })} disabled={loading} rows={4} maxLength={1600} required />
                        </div>
                        <div className="field-row">
                            <label>Detail Paragraph 3<span className="required-star">*</span></label>
                            <textarea value={post.detailParagraphThree} onChange={(e) => updatePost(post.localKey, { detailParagraphThree: e.target.value })} disabled={loading} rows={4} maxLength={1600} required />
                        </div>
                        <div className="field-row">
                            <label>Image</label>
                            <input
                                type="file"
                                accept="image/*"
                                onChange={(e) => updatePost(post.localKey, { imageFile: e.target.files?.[0] ?? null })}
                                disabled={loading}
                            />
                            {post.imageFile && <span className="file-note">Selected: {post.imageFile.name}</span>}
                            {post.image && <img className="landing-preview" src={imageUrl(post.image)} alt={`${post.title || "Post"} preview`} />}
                            {!post.image && !post.imageFile && <div className="landing-placeholder">No image selected.</div>}
                        </div>
                    </article>
                ))}
            </section>
        </>
    );
}
