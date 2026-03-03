"use client";

export default function SettingsPage() {
    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>System Settings</h1>
                    <p className="panel-sub">Control platform identity, token rules, and gateway availability.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn">Save Settings</button>
                </div>
            </div>

            <section className="form-grid">
                <article className="settings-card">
                    <h2>Platform Settings</h2>
                    <div className="field-row">
                        <label>Platform Name</label>
                        <input defaultValue="SattaPatta" />
                    </div>
                    <div className="field-row">
                        <label>Support Email</label>
                        <input defaultValue="support@sattapatta.com" />
                    </div>
                    <div className="switch-row">
                        <span>Maintenance Mode</span>
                        <input type="checkbox" />
                    </div>
                </article>

                <article className="settings-card">
                    <h2>Token Settings</h2>
                    <div className="field-row">
                        <label>Token Price (Rs.)</label>
                        <input type="number" defaultValue={100} />
                    </div>
                    <div className="field-row">
                        <label>Tokens Per Listing</label>
                        <input type="number" defaultValue={1} />
                    </div>
                    <div className="field-row">
                        <label>Boost Cost (Tokens)</label>
                        <input type="number" defaultValue={2} />
                    </div>
                </article>

                <article className="settings-card">
                    <h2>Payment Gateways</h2>
                    <div className="switch-row">
                        <span>Enable ESEWA</span>
                        <input type="checkbox" defaultChecked />
                    </div>
                    <div className="switch-row">
                        <span>Enable Khalti</span>
                        <input type="checkbox" defaultChecked />
                    </div>
                    <div className="switch-row">
                        <span>Enable Bank Transfer</span>
                        <input type="checkbox" defaultChecked />
                    </div>
                </article>

                <article className="settings-card">
                    <h2>Audit Controls</h2>
                    <div className="field-row">
                        <label>Default Timezone</label>
                        <select defaultValue="Asia/Kathmandu">
                            <option value="Asia/Kathmandu">Asia/Kathmandu</option>
                            <option value="Asia/Kolkata">Asia/Kolkata</option>
                            <option value="UTC">UTC</option>
                        </select>
                    </div>
                    <div className="field-row">
                        <label>Log Retention (days)</label>
                        <input type="number" defaultValue={45} />
                    </div>
                    <div className="switch-row">
                        <span>Email Error Alerts</span>
                        <input type="checkbox" defaultChecked />
                    </div>
                </article>
            </section>
        </>
    );
}
