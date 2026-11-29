import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api/api";
import { useAuth } from "../context/useAuth";

export default function Dashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [counts, setCounts] = useState({
    bookings: null,
    centers: null,
    technicians: null,
    invoices: null,
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    const isAdminOrTech = user.role === "ADMIN" || user.role === "TECHNICIAN";
    const canViewInvoices = user.role === "ADMIN" || user.role === "CUSTOMER";

    Promise.allSettled([
      api.bookings.list(),
      api.centers.list(),
      isAdminOrTech ? api.technicians.list() : Promise.resolve(null),
      canViewInvoices ? api.invoices.list() : Promise.resolve(null),
    ])
      .then(([bookingsRes, centersRes, techniciansRes, invoicesRes]) => {
        if (!active) return;
        setCounts({
          bookings: bookingsRes.status === "fulfilled" && Array.isArray(bookingsRes.value)
            ? bookingsRes.value.length
            : 0,
          centers: centersRes.status === "fulfilled" && Array.isArray(centersRes.value)
            ? centersRes.value.length
            : 0,
          technicians: isAdminOrTech && techniciansRes.status === "fulfilled" && Array.isArray(techniciansRes.value)
            ? techniciansRes.value.length
            : null,
          invoices: canViewInvoices && invoicesRes.status === "fulfilled" && Array.isArray(invoicesRes.value)
            ? invoicesRes.value.length
            : null,
        });
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => { active = false; };
  }, [user.role]);

  const stats = [
    {
      title: user.role === "CUSTOMER" ? "My Bookings" : "Total Bookings",
      value: loading ? "…" : counts.bookings ?? "0",
      note: "Live · Booking Service",
      icon: "▦",
      color: "blue",
    },
    {
      title: "Service Centers",
      value: loading ? "…" : counts.centers ?? "0",
      note: "Live · Service Center Service",
      icon: "▤",
      color: "green",
    },
    {
      title: "Technicians",
      value: counts.technicians === null ? "Restricted" : (loading ? "…" : counts.technicians),
      note: counts.technicians === null ? "Admin & Technician view" : "Live · Booking Service",
      icon: "♙",
      color: "purple",
    },
    {
      title: "Invoices",
      value: counts.invoices === null ? "Restricted" : (loading ? "…" : counts.invoices),
      note: counts.invoices === null ? "Admin view" : "Live · Billing Service",
      icon: "▧",
      color: "orange",
    },
  ];

  return (
    <div className="page-content">
      <section className="page-heading">
        <div>
          <p className="eyebrow">OVERVIEW</p>
          <h1>Fleet operations dashboard</h1>
          <p className="muted">Live operational summary for {user.username}.</p>
        </div>
      </section>
      <section className="stats-grid">
        {stats.map((stat) => (
          <article className="stat-card" key={stat.title}>
            <div className={`stat-icon ${stat.color}`}>{stat.icon}</div>
            <div className="stat-main">
              <p>{stat.title}</p>
              <h2>{stat.value}</h2>
              <span className="stat-change">{stat.note}</span>
            </div>
          </article>
        ))}
      </section>
      <section className="middle-grid">
        <article className="hero-card">
          <div className="hero-copy">
            <span className="hero-kicker">PRECISIONAUTO CARE</span>
            <h2>Keep your fleet<br />running smoothly.</h2>
            <p>Manage bookings, service centers, technicians and maintenance records in one place.</p>
            <button className="hero-button" onClick={() => navigate("/bookings")}>View Bookings</button>
          </div>
          <div className="hero-art" aria-hidden="true">
            <div className="hero-circle" />
            <div className="road-line" />
            <div className="car-emoji">🚘</div>
          </div>
        </article>
        <article className="panel recent-panel">
          <div className="panel-heading">
            <div>
              <h3>Quick actions</h3>
              <p>Manage your maintenance workflow.</p>
            </div>
          </div>
          <div className="dashboard-actions">
            <button className="secondary-button" onClick={() => navigate("/bookings")}>Manage bookings</button>
            {(user.role === "ADMIN" || user.role === "TECHNICIAN") && (
              <button className="secondary-button" onClick={() => navigate("/service-records")}>View service records</button>
            )}
            {user.role === "ADMIN" && (
              <button className="secondary-button" onClick={() => navigate("/invoices")}>Review invoices</button>
            )}
            {user.role === "CUSTOMER" && (
              <>
                <button className="secondary-button" onClick={() => navigate("/invoices")}>View my invoices</button>
                <button className="secondary-button" onClick={() => navigate("/service-centers")}>Browse service centers</button>
              </>
            )}
          </div>
        </article>
      </section>
    </div>
  );
}
