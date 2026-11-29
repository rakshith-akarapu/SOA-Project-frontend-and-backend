import { useState } from "react";
import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/useAuth";

const menuItems = [
  ["/", "Dashboard", "⌂", ["ADMIN", "TECHNICIAN", "CUSTOMER"]],
  ["/bookings", "Bookings", "▦", ["ADMIN", "TECHNICIAN", "CUSTOMER"]],
  ["/service-centers", "Service Centers", "▤", ["ADMIN", "TECHNICIAN", "CUSTOMER"]],
  ["/technicians", "Technicians", "♙", ["ADMIN", "TECHNICIAN"]],
  ["/service-records", "Service Records", "▧", ["ADMIN", "TECHNICIAN"]],
  ["/invoices", "Invoices", "▤", ["ADMIN", "CUSTOMER"]],
  ["/reports", "Reports", "◔", ["ADMIN", "TECHNICIAN"]],
];

export default function Shell({ children }) {
  const { user, signOut } = useAuth();
  const [open, setOpen] = useState(false);
  const navigate = useNavigate();
  const initials = user.username.charAt(0).toUpperCase();
  const visibleMenuItems = menuItems.filter(([, , , roles]) => roles.includes(user.role));

  function logout() {
    signOut();
    navigate("/login", { replace: true });
  }

  return (
    <div className="app-shell">
      <button
        className="mobile-menu"
        aria-label="Open navigation"
        aria-expanded={open}
        onClick={() => setOpen(true)}
      >
        ☰
      </button>
      {open && (
        <button className="nav-scrim" aria-label="Close navigation" onClick={() => setOpen(false)} />
      )}
      <aside className={`sidebar ${open ? "sidebar-open" : ""}`}>
        <div className="brand">
          <div className="brand-mark">↗</div>
          <div>
            <h2>Precision<span>Auto</span></h2>
            <p>CARE MANAGEMENT</p>
          </div>
          <button className="mobile-close" aria-label="Close navigation" onClick={() => setOpen(false)}>×</button>
        </div>
        <p className="nav-label">WORKSPACE</p>
        <nav className="navigation">
          {visibleMenuItems.map(([to, label, icon]) => (
            <NavLink
              end={to === "/"}
              key={to}
              to={to}
              className={({ isActive }) => `nav-item ${isActive ? "selected" : ""}`}
              onClick={() => setOpen(false)}
            >
              <span className="nav-icon">{icon}</span>
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <NavLink
            to="/settings"
            className={({ isActive }) => `nav-item ${isActive ? "selected" : ""}`}
            onClick={() => setOpen(false)}
          >
            <span className="nav-icon">⚙</span>
            Settings
          </NavLink>
          <div className="admin-profile">
            <div className="avatar">{initials}</div>
            <div className="profile-copy">
              <strong>{user.username}</strong>
              <span>{user.role}</span>
            </div>
            <button className="logout-button" onClick={logout}>Log out</button>
          </div>
        </div>
      </aside>
      <main className="main-area">
        <header className="topbar">
          <div className="topbar-title">Operations workspace</div>
          <div className="topbar-right">
            <div className="top-avatar">{initials}</div>
            <strong className="top-admin">{user.username}</strong>
          </div>
        </header>
        {children}
      </main>
    </div>
  );
}
