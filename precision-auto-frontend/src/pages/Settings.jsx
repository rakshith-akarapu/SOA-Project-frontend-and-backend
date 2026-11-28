import { useState } from "react";
import { useAuth } from "../context/useAuth";

const PREFS_KEY = "precisionauto.preferences";
const defaultPrefs = {
  serviceCenter: "Hyderabad Central",
  currency: "INR (₹)",
  emailNotifications: true,
  bookingAlerts: true,
  invoiceAlerts: false,
  compactView: false,
};

function loadPreferences() {
  try {
    const raw = localStorage.getItem(PREFS_KEY);
    return raw ? { ...defaultPrefs, ...JSON.parse(raw) } : defaultPrefs;
  } catch {
    return defaultPrefs;
  }
}

export default function Settings() {
  const { user } = useAuth();
  const [preferences, setPreferences] = useState(loadPreferences);
  const [savedMessage, setSavedMessage] = useState("");

  function updatePreference(field, value) {
    setPreferences((previous) => ({ ...previous, [field]: value }));
    setSavedMessage("");
  }

  function saveSettings(event) {
    event.preventDefault();
    localStorage.setItem(PREFS_KEY, JSON.stringify(preferences));
    setSavedMessage("Preferences saved to your browser.");
  }

  return (
    <div className="settings-page">
      <section className="page-heading">
        <div>
          <p className="eyebrow">WORKSPACE CONFIGURATION</p>
          <h1>Settings</h1>
          <p className="muted">View your account details and configure application preferences.</p>
        </div>
      </section>

      <form className="settings-layout" onSubmit={saveSettings}>
        <section className="panel settings-panel">
          <div className="settings-section-heading">
            <div className="settings-section-icon">◉</div>
            <div>
              <h2>Authenticated Account</h2>
              <p className="muted">Identity loaded from your active session token.</p>
            </div>
          </div>

          <div className="settings-profile-preview">
            <div className="settings-avatar">
              {(user?.username || "U").charAt(0).toUpperCase()}
            </div>
            <div>
              <strong>{user?.username || "User"}</strong>
              <span>{user?.role || "CUSTOMER"}</span>
            </div>
          </div>

          <div className="settings-form-grid">
            <label>
              Username
              <input value={user?.username || ""} disabled readOnly />
            </label>
            <label>
              User ID
              <input value={user?.userId ?? "—"} disabled readOnly />
            </label>
            <label>
              Role
              <input value={user?.role || ""} disabled readOnly />
            </label>
          </div>
        </section>

        <section className="panel settings-panel">
          <div className="settings-section-heading">
            <div className="settings-section-icon">⚙</div>
            <div>
              <h2>Application Preferences</h2>
              <p className="muted">Choose your default service center and currency.</p>
            </div>
          </div>

          <div className="settings-form-grid">
            <label>
              Default Service Center
              <select
                value={preferences.serviceCenter}
                onChange={(e) => updatePreference("serviceCenter", e.target.value)}
              >
                <option>Hyderabad Central</option>
                <option>Vijayawada Center</option>
                <option>Guntur Center</option>
              </select>
            </label>

            <label>
              Currency
              <select
                value={preferences.currency}
                onChange={(e) => updatePreference("currency", e.target.value)}
              >
                <option>INR (₹)</option>
                <option>USD ($)</option>
              </select>
            </label>
          </div>
        </section>

        <section className="panel settings-panel">
          <div className="settings-section-heading">
            <div className="settings-section-icon">♧</div>
            <div>
              <h2>Notifications</h2>
              <p className="muted">Choose which alerts you want enabled in this browser.</p>
            </div>
          </div>

          <div className="settings-toggles">
            <label className="settings-toggle-row">
              <span>
                <strong>Email Notifications</strong>
                <small>General updates and announcements</small>
              </span>
              <input
                type="checkbox"
                checked={preferences.emailNotifications}
                onChange={(e) => updatePreference("emailNotifications", e.target.checked)}
              />
            </label>

            <label className="settings-toggle-row">
              <span>
                <strong>Booking Alerts</strong>
                <small>Notifications about new and changed bookings</small>
              </span>
              <input
                type="checkbox"
                checked={preferences.bookingAlerts}
                onChange={(e) => updatePreference("bookingAlerts", e.target.checked)}
              />
            </label>

            <label className="settings-toggle-row">
              <span>
                <strong>Invoice Alerts</strong>
                <small>Reminders for outstanding invoices</small>
              </span>
              <input
                type="checkbox"
                checked={preferences.invoiceAlerts}
                onChange={(e) => updatePreference("invoiceAlerts", e.target.checked)}
              />
            </label>

            <label className="settings-toggle-row">
              <span>
                <strong>Compact View</strong>
                <small>Use a denser layout where supported</small>
              </span>
              <input
                type="checkbox"
                checked={preferences.compactView}
                onChange={(e) => updatePreference("compactView", e.target.checked)}
              />
            </label>
          </div>
        </section>

        <div className="settings-save-row">
          <p className="settings-save-message" role="status">{savedMessage}</p>
          <button type="submit" className="primary-button">Save Preferences</button>
        </div>
      </form>
    </div>
  );
}
