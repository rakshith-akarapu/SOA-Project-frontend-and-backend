
import { useState } from "react";

export default function Settings() {
  const [profile, setProfile] = useState({
    name: "Admin User",
    email: "admin@precisionauto.com",
    phone: "",
    role: "System Administrator",
  });

  const [preferences, setPreferences] = useState({
    serviceCenter: "Hyderabad Central",
    currency: "INR (₹)",
    emailNotifications: true,
    bookingAlerts: true,
    invoiceAlerts: false,
    compactView: false,
  });

  const [savedMessage, setSavedMessage] = useState("");

  function updateProfile(field, value) {
    setProfile((previous) => ({ ...previous, [field]: value }));
    setSavedMessage("");
  }

  function updatePreference(field, value) {
    setPreferences((previous) => ({ ...previous, [field]: value }));
    setSavedMessage("");
  }

  function saveSettings(event) {
    event.preventDefault();
    setSavedMessage(
      "Settings updated in this session. They are not yet saved to a backend."
    );
  }

  return (
    <div className="settings-page">
      <section className="page-heading">
        <div>
          <p className="eyebrow">WORKSPACE CONFIGURATION</p>
          <h1>Settings</h1>
          <p className="muted">
            Manage your administrator profile and application preferences.
          </p>
        </div>
      </section>

      <form className="settings-layout" onSubmit={saveSettings}>
        <section className="panel settings-panel">
          <div className="settings-section-heading">
            <div className="settings-section-icon">◉</div>
            <div>
              <h2>Administrator Profile</h2>
              <p className="muted">
                Update the contact details displayed for your account.
              </p>
            </div>
          </div>

          <div className="settings-profile-preview">
            <div className="settings-avatar">
              {profile.name.trim().charAt(0).toUpperCase() || "A"}
            </div>
            <div>
              <strong>{profile.name || "Administrator"}</strong>
              <span>{profile.role}</span>
            </div>
          </div>

          <div className="settings-form-grid">
            <label>
              Full Name
              <input
                required
                value={profile.name}
                onChange={(e) => updateProfile("name", e.target.value)}
                placeholder="Enter your name"
              />
            </label>

            <label>
              Email Address
              <input
                required
                type="email"
                value={profile.email}
                onChange={(e) => updateProfile("email", e.target.value)}
                placeholder="admin@example.com"
              />
            </label>

            <label>
              Phone Number
              <input
                type="tel"
                value={profile.phone}
                onChange={(e) => updateProfile("phone", e.target.value)}
                placeholder="Enter phone number"
              />
            </label>

            <label>
              Role
              <input value={profile.role} disabled readOnly />
            </label>
          </div>
        </section>

        <section className="panel settings-panel">
          <div className="settings-section-heading">
            <div className="settings-section-icon">⚙</div>
            <div>
              <h2>Application Preferences</h2>
              <p className="muted">
                Choose your default service center and currency.
              </p>
            </div>
          </div>

          <div className="settings-form-grid">
            <label>
              Default Service Center
              <select
                value={preferences.serviceCenter}
                onChange={(e) =>
                  updatePreference("serviceCenter", e.target.value)
                }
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
                onChange={(e) =>
                  updatePreference("currency", e.target.value)
                }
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
              <p className="muted">
                Choose which alerts you want enabled in this demo.
              </p>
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
                onChange={(e) =>
                  updatePreference("emailNotifications", e.target.checked)
                }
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
                onChange={(e) =>
                  updatePreference("bookingAlerts", e.target.checked)
                }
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
                onChange={(e) =>
                  updatePreference("invoiceAlerts", e.target.checked)
                }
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
                onChange={(e) =>
                  updatePreference("compactView", e.target.checked)
                }
              />
            </label>
          </div>
        </section>

        <div className="settings-save-row">
          <p className="settings-save-message" role="status">
            {savedMessage}
          </p>
          <button type="submit" className="primary-button">
            Save Preferences
          </button>
        </div>
      </form>
    </div>
  );
}
