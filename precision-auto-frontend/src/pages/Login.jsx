import { useState } from "react";
import { Navigate, NavLink, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/useAuth";

export default function Login() {
  const { user, signIn } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ username: "", password: "" });
  const [show, setShow] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/" replace />;

  async function submit(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      await signIn(form);
      navigate(location.state?.from || "/", { replace: true });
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
          <p className="eyebrow">SECURE ACCESS</p>
          <h1>Welcome back</h1>
          <p className="muted">Sign in with your PrecisionAuto Care username and password.</p>
        </div>
        {location.state?.registered && (
          <p className="auth-success" role="status">Account created. You can now sign in.</p>
        )}
        <form className="auth-form" onSubmit={submit}>
          <label htmlFor="login-username">
            Username
            <input
              id="login-username"
              required
              autoComplete="username"
              value={form.username}
              onChange={(event) => setForm({ ...form, username: event.target.value })}
            />
          </label>
          <label htmlFor="login-password">
            Password
            <span className="password-field">
              <input
                id="login-password"
                required
                autoComplete="current-password"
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
          {error && <p className="auth-error" role="alert">{error}</p>}
          <button className="primary-button auth-submit" disabled={busy}>
            {busy ? "Signing in…" : "Sign in"}
          </button>
        </form>
        <p className="auth-note">
          New to PrecisionAuto Care? <NavLink to="/register">Create a customer account</NavLink>
        </p>
      </section>
    </main>
  );
}
