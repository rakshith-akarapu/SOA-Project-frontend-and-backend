import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { BrowserRouter, Navigate, NavLink, Route, Routes, useLocation, useNavigate } from "react-router-dom";
import "./App.css";
import { authStorage, login, register } from "./api/api";
import Bookings from "./pages/Bookings";
import ServiceCenters from "./pages/ServiceCenters";
import Technicians from "./pages/Technicians";
import ServiceRecords from "./pages/ServiceRecords";
import Billing from "./pages/Billing";
import Reports from "./pages/Reports";
import Settings from "./pages/Settings";

const AuthContext = createContext(null);
const menuItems = [
  ["/", "Dashboard", "⌂", ["ADMIN", "TECHNICIAN", "CUSTOMER"]],
  ["/bookings", "Bookings", "▦", ["ADMIN", "TECHNICIAN"]],
  ["/service-centers", "Service Centers", "▤", ["ADMIN", "TECHNICIAN", "CUSTOMER"]],
  ["/technicians", "Technicians", "♙", ["ADMIN", "TECHNICIAN"]],
  ["/service-records", "Service Records", "▧", ["ADMIN", "TECHNICIAN"]],
  ["/invoices", "Invoices", "▤", ["ADMIN"]],
  ["/reports", "Reports", "◔", ["ADMIN", "TECHNICIAN"]],
];
const stats = [{ title: "Total Bookings", value: "24", icon: "▦", color: "blue" }, { title: "Service Centers", value: "5", icon: "▤", color: "green" }, { title: "Technicians", value: "18", icon: "♙", color: "purple" }, { title: "Invoices", value: "16", icon: "▧", color: "orange" }];

function tokenUser(token) {
  try {
    const payload = JSON.parse(atob(token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/")));
    return payload.exp && payload.exp * 1000 < Date.now() ? null : { username: payload.sub || "User", role: payload.role || "Authenticated user" };
  } catch { return null; }
}
function AuthProvider({ children }) {
  const [user, setUser] = useState(() => tokenUser(authStorage.getToken()));
  useEffect(() => {
    const clearSession = () => setUser(null);
    window.addEventListener("precisionauto:unauthorized", clearSession);
    return () => window.removeEventListener("precisionauto:unauthorized", clearSession);
  }, []);
  const value = useMemo(() => ({ user, async signIn(credentials) { const token = await login(credentials); const nextUser = tokenUser(token); if (!nextUser) throw new Error("The sign-in response did not contain a valid token."); authStorage.setToken(token); setUser(nextUser); }, signOut() { authStorage.clear(); setUser(null); } }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
const useAuth = () => useContext(AuthContext);
function ProtectedRoute({ children }) { const { user } = useAuth(); const location = useLocation(); return user ? children : <Navigate to="/login" replace state={{ from: location.pathname }} />; }
function RoleRoute({ roles, children }) {
  const { user } = useAuth();
  return roles.includes(user?.role) ? children : <Navigate to="/" replace />;
}

function LoginPage() {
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
        <div className="auth-brand"><div className="brand-mark">↗</div><div><strong>Precision<span>Auto</span></strong><small>CARE MANAGEMENT</small></div></div>
        <div><p className="eyebrow">SECURE ACCESS</p><h1>Welcome back</h1><p className="muted">Sign in with your PrecisionAuto Care username and password.</p></div>
        {location.state?.registered && <p className="auth-success" role="status">Account created. You can now sign in.</p>}
        <form className="auth-form" onSubmit={submit}>
          <label htmlFor="login-username">Username<input id="login-username" required autoComplete="username" value={form.username} onChange={(event) => setForm({ ...form, username: event.target.value })} /></label>
          <label htmlFor="login-password">Password<span className="password-field"><input id="login-password" required autoComplete="current-password" type={show ? "text" : "password"} value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} /><button type="button" onClick={() => setShow(!show)} aria-label={show ? "Hide password" : "Show password"}>{show ? "Hide" : "Show"}</button></span></label>
          {error && <p className="auth-error" role="alert">{error}</p>}
          <button className="primary-button auth-submit" disabled={busy}>{busy ? "Signing in…" : "Sign in"}</button>
        </form>
        <p className="auth-note">New to PrecisionAuto Care? <NavLink to="/register">Create a customer account</NavLink></p>
      </section>
    </main>
  );
}

function RegisterPage() {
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
        <div className="auth-brand"><div className="brand-mark">↗</div><div><strong>Precision<span>Auto</span></strong><small>CARE MANAGEMENT</small></div></div>
        <div><p className="eyebrow">CUSTOMER ACCOUNT</p><h1>Create your account</h1><p className="muted">Register with a username and password to access PrecisionAuto Care.</p></div>
        <form className="auth-form" onSubmit={submit}>
          <label htmlFor="register-username">Username<input id="register-username" required minLength="3" maxLength="50" autoComplete="username" value={form.username} onChange={(event) => setForm({ ...form, username: event.target.value })} /></label>
          <label htmlFor="register-password">Password<span className="password-field"><input id="register-password" required minLength="8" autoComplete="new-password" type={show ? "text" : "password"} value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} /><button type="button" onClick={() => setShow(!show)} aria-label={show ? "Hide password" : "Show password"}>{show ? "Hide" : "Show"}</button></span></label>
          <label htmlFor="register-confirm-password">Confirm password<input id="register-confirm-password" required minLength="8" autoComplete="new-password" type="password" value={form.confirmPassword} onChange={(event) => setForm({ ...form, confirmPassword: event.target.value })} /></label>
          {error && <p className="auth-error" role="alert">{error}</p>}
          <button className="primary-button auth-submit" disabled={busy}>{busy ? "Creating account…" : "Create account"}</button>
        </form>
        <p className="auth-note">Registration creates a customer account. Administrator and technician accounts are not available through public registration. <NavLink to="/login">Back to sign in</NavLink></p>
      </section>
    </main>
  );
}

function Dashboard() { const navigate = useNavigate(); return <div className="page-content"><section className="page-heading"><div><p className="eyebrow">OVERVIEW</p><h1>Fleet operations dashboard</h1><p className="muted">A quick view of today’s maintenance activity.</p></div></section><section className="stats-grid">{stats.map((stat) => <article className="stat-card" key={stat.title}><div className={`stat-icon ${stat.color}`}>{stat.icon}</div><div className="stat-main"><p>{stat.title}</p><h2>{stat.value}</h2><span className="stat-change">Sample data</span></div></article>)}</section><section className="middle-grid"><article className="hero-card"><div className="hero-copy"><span className="hero-kicker">PRECISIONAUTO CARE</span><h2>Keep your fleet<br />running smoothly.</h2><p>Manage bookings, service centers, technicians and maintenance records in one place.</p><button className="hero-button" onClick={() => navigate("/bookings")}>View Bookings</button></div><div className="hero-art" aria-hidden="true"><div className="hero-circle" /><div className="road-line" /><div className="car-emoji">🚘</div></div></article><article className="panel recent-panel"><div className="panel-heading"><div><h3>Quick actions</h3><p>Manage your maintenance workflow.</p></div></div><div className="dashboard-actions"><button className="secondary-button" onClick={() => navigate("/bookings")}>Manage bookings</button><button className="secondary-button" onClick={() => navigate("/service-records")}>View service records</button><button className="secondary-button" onClick={() => navigate("/invoices")}>Review invoices</button></div></article></section><p className="demo-note">Dashboard figures are sample data until the operational endpoints are integrated.</p></div>; }
function Page({ children }) { return <div className="page-content">{children}</div>; }
function Shell() {
  const { user, signOut } = useAuth(); const [open, setOpen] = useState(false); const navigate = useNavigate(); const initials = user.username.charAt(0).toUpperCase();
  const visibleMenuItems = menuItems.filter(([, , , roles]) => roles.includes(user.role));
  function logout() { signOut(); navigate("/login", { replace: true }); }
  return <div className="app-shell"><button className="mobile-menu" aria-label="Open navigation" aria-expanded={open} onClick={() => setOpen(true)}>☰</button>{open && <button className="nav-scrim" aria-label="Close navigation" onClick={() => setOpen(false)} /> }<aside className={`sidebar ${open ? "sidebar-open" : ""}`}><div className="brand"><div className="brand-mark">↗</div><div><h2>Precision<span>Auto</span></h2><p>CARE MANAGEMENT</p></div><button className="mobile-close" aria-label="Close navigation" onClick={() => setOpen(false)}>×</button></div><p className="nav-label">WORKSPACE</p><nav className="navigation">{visibleMenuItems.map(([to, label, icon]) => <NavLink end={to === "/"} key={to} to={to} className={({ isActive }) => `nav-item ${isActive ? "selected" : ""}`} onClick={() => setOpen(false)}><span className="nav-icon">{icon}</span>{label}</NavLink>)}</nav><div className="sidebar-bottom"><NavLink to="/settings" className={({ isActive }) => `nav-item ${isActive ? "selected" : ""}`} onClick={() => setOpen(false)}><span className="nav-icon">⚙</span>Settings</NavLink><div className="admin-profile"><div className="avatar">{initials}</div><div className="profile-copy"><strong>{user.username}</strong><span>{user.role}</span></div><button className="logout-button" onClick={logout}>Log out</button></div></div></aside><main className="main-area"><header className="topbar"><div className="topbar-title">Operations workspace</div><div className="topbar-right"><div className="top-avatar">{initials}</div><strong className="top-admin">{user.username}</strong></div></header><Routes><Route path="/" element={<Dashboard />} /><Route path="/bookings" element={<RoleRoute roles={["ADMIN", "TECHNICIAN"]}><Page><Bookings /></Page></RoleRoute>} /><Route path="/service-centers" element={<RoleRoute roles={["ADMIN", "TECHNICIAN", "CUSTOMER"]}><Page><ServiceCenters canManage={user.role === "ADMIN"} /></Page></RoleRoute>} /><Route path="/technicians" element={<RoleRoute roles={["ADMIN", "TECHNICIAN"]}><Page><Technicians /></Page></RoleRoute>} /><Route path="/service-records" element={<RoleRoute roles={["ADMIN", "TECHNICIAN"]}><Page><ServiceRecords /></Page></RoleRoute>} /><Route path="/invoices" element={<RoleRoute roles={["ADMIN"]}><Page><Billing /></Page></RoleRoute>} /><Route path="/reports" element={<RoleRoute roles={["ADMIN", "TECHNICIAN"]}><Page><Reports /></Page></RoleRoute>} /><Route path="/settings" element={<Page><Settings /></Page>} /><Route path="*" element={<Navigate to="/" replace />} /></Routes></main></div>;
}
export default function App() { return <BrowserRouter><AuthProvider><Routes><Route path="/login" element={<LoginPage />} /><Route path="/register" element={<RegisterPage />} /><Route path="/*" element={<ProtectedRoute><Shell /></ProtectedRoute>} /></Routes></AuthProvider></BrowserRouter>; }
