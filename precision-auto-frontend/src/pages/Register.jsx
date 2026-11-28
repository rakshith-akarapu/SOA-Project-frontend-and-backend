import { useState } from "react";
import { Navigate, NavLink, useNavigate } from "react-router-dom";
import { register } from "../api/api";
import { useAuth } from "../context/useAuth";

export default function Register() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ username: "", password: "", confirmPassword: "" });
  const [show, setShow] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/" replace />;

  async function submit(event) {
    event.preventDefault();
    setError("");
    if (form.password !== form.confirmPassword) {
      setError("Passwords do not match.");
      return;
    }
    setBusy(true);
    try {
      await register({ username: form.username.trim(), password: form.password });
      navigate("/login", { replace: true, state: { registered: true } });
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <div className="auth-brand">
          <div className="brand-mark">↗</div>
          <div>
            <strong>Precision<span>Auto</span></strong>
            <small>CARE MANAGEMENT</small>
          </div>
        </div>
        <div>
          <p className="eyebrow">CUSTOMER ACCOUNT</p>
          <h1>Create your account</h1>
          <p className="muted">Register with a username and password to access PrecisionAuto Care.</p>
        </div>
        <form className="auth-form" onSubmit={submit}>
          <label htmlFor="register-username">
            Username
            <input
              id="register-username"
              required
              minLength="3"
              maxLength="50"
              autoComplete="username"
              value={form.username}
              onChange={(event) => setForm({ ...form, username: event.target.value })}
            />
          </label>
          <label htmlFor="register-password">
            Password
            <span className="password-field">
              <input
                id="register-password"
                required
                minLength="8"
                autoComplete="new-password"
                type={show ? "text" : "password"}
                value={form.password}
                onChange={(event) => setForm({ ...form, password: event.target.value })}
              />
              <button
                type="button"
                onClick={() => setShow(!show)}
                aria-label={show ? "Hide password" : "Show password"}
              >
                {show ? "Hide" : "Show"}
              </button>
            </span>
          </label>
          <label htmlFor="register-confirm-password">
            Confirm password
            <input
              id="register-confirm-password"
              required
              minLength="8"
              autoComplete="new-password"
              type="password"
              value={form.confirmPassword}
              onChange={(event) => setForm({ ...form, confirmPassword: event.target.value })}
            />
          </label>
          {error && <p className="auth-error" role="alert">{error}</p>}
          <button className="primary-button auth-submit" disabled={busy}>
            {busy ? "Creating account…" : "Create account"}
          </button>
        </form>
        <p className="auth-note">
          Registration creates a customer account. Administrator and technician accounts are not available through public registration.{" "}
          <NavLink to="/login">Back to sign in</NavLink>
        </p>
      </section>
    </main>
  );
}
