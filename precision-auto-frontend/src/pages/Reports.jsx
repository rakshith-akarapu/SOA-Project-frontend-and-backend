import { useEffect, useMemo, useState } from "react";
import { api } from "../api/api";
import { useAuth } from "../context/useAuth";

const PERIOD_DAYS = {
  "Last 7 days": 7,
  "Last 30 days": 30,
  "Last 90 days": 90,
};

function isWithinDays(dateString, days) {
  if (!dateString) return true;
  const parsed = new Date(`${dateString}T00:00:00`);
  if (Number.isNaN(parsed.getTime())) return true;
  const cutoff = new Date();
  cutoff.setDate(cutoff.getDate() - days);
  return parsed >= cutoff;
}

export default function Reports() {
  const { user } = useAuth();
  const [period, setPeriod] = useState("Last 30 days");
  const [bookings, setBookings] = useState([]);
  const [records, setRecords] = useState([]);
  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    const isAdmin = user?.role === "ADMIN";
    Promise.allSettled([
      api.bookings.list(),
      api.records.list(),
      isAdmin ? api.invoices.list() : Promise.resolve([]),
    ])
      .then(([bookingsRes, recordsRes, invoicesRes]) => {
        if (!active) return;
        if (bookingsRes.status === "fulfilled") setBookings(bookingsRes.value || []);
        else setError(bookingsRes.reason?.message || "Failed to load bookings.");

        if (recordsRes.status === "fulfilled") setRecords(recordsRes.value || []);
        if (invoicesRes.status === "fulfilled") setInvoices(invoicesRes.value || []);
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, [user?.role]);

  const analytics = useMemo(() => {
    const days = PERIOD_DAYS[period];
    const periodBookings = bookings.filter((b) => isWithinDays(b.serviceDate, days));
    const periodInvoices = invoices.filter((i) => isWithinDays(i.invoiceDate, days));
    const periodRecords = records.filter((r) => isWithinDays(r.serviceDate, days));

    const totalBookings = periodBookings.length;
    const completed = periodBookings.filter((b) => b.status === "COMPLETED").length;
    const pending = periodBookings.filter((b) => b.status !== "COMPLETED" && b.status !== "CANCELLED").length;
    const revenue = periodInvoices.reduce((sum, inv) => sum + Number(inv.amount || 0), 0);
    const completionRate = totalBookings === 0 ? 0 : Math.round((completed / totalBookings) * 100);

    const serviceCounts = new Map();
    for (const booking of periodBookings) {
      const key = booking.serviceType || "Other";
      serviceCounts.set(key, (serviceCounts.get(key) || 0) + 1);
    }
    const maxService = Math.max(1, ...serviceCounts.values());
    const popularServices = [...serviceCounts.entries()]
      .sort((a, b) => b[1] - a[1])
      .slice(0, 5)
      .map(([name, count]) => ({ name, count, percent: Math.round((count / maxService) * 100) }));

    const techCounts = new Map();
    for (const record of periodRecords) {
      const name = record.technicianName || "Unassigned";
      techCounts.set(name, (techCounts.get(name) || 0) + 1);
    }
    const techPerformance = [...techCounts.entries()]
      .sort((a, b) => b[1] - a[1])
      .map(([name, jobs]) => ({ name, jobs }));

    return {
      totalBookings,
      completed,
      pending,
      revenue,
      completionRate,
      popularServices,
      techPerformance,
    };
  }, [bookings, invoices, records, period]);

  function exportReport() {
    const rows = [
      ["Metric", "Value"],
      ["Reporting Period", period],
      ["Total Revenue (INR)", analytics.revenue],
      ["Total Bookings", analytics.totalBookings],
      ["Completed Bookings", analytics.completed],
      ["Active/Pending Bookings", analytics.pending],
      [],
      ["Popular Services", "Jobs"],
      ...analytics.popularServices.map((service) => [service.name, service.count]),
      [],
      ["Technician", "Jobs Assigned"],
      ...analytics.techPerformance.map((tech) => [tech.name, tech.jobs]),
    ];

    const csv = rows
      .map((row) => row.map((cell) => `"${String(cell ?? "").replaceAll('"', '""')}"`).join(","))
      .join("\n");

    const url = URL.createObjectURL(new Blob([csv], { type: "text/csv;charset=utf-8;" }));
    const link = document.createElement("a");
    link.href = url;
    link.download = "precisionauto-report.csv";
    link.click();
    URL.revokeObjectURL(url);
  }

  return (
    <div className="reports-page">
      <section className="page-heading reports-heading">
        <div>
          <p className="eyebrow">BUSINESS INTELLIGENCE</p>
          <h1>Reports &amp; Analytics</h1>
          <p className="muted">Live operational performance across bookings, service records, and billing.</p>
        </div>

        <div className="reports-heading-actions">
          <select value={period} onChange={(e) => setPeriod(e.target.value)} aria-label="Reporting period">
            <option>Last 7 days</option>
            <option>Last 30 days</option>
            <option>Last 90 days</option>
          </select>
          <button className="primary-button" onClick={exportReport}>Export CSV</button>
        </div>
      </section>

      {error && <p className="inline-notice" role="alert">{error}</p>}

      <section className="reports-stats">
        <div className="panel reports-stat">
          <span>Total Revenue</span>
          <h2>{user?.role === "ADMIN" ? `₹${analytics.revenue.toLocaleString("en-IN")}` : "Admin only"}</h2>
          <small>For {period.toLowerCase()}</small>
        </div>

        <div className="panel reports-stat">
          <span>Total Bookings</span>
          <h2>{loading ? "…" : analytics.totalBookings}</h2>
          <small>Bookings recorded</small>
        </div>

        <div className="panel reports-stat">
          <span>Completed Jobs</span>
          <h2>{loading ? "…" : analytics.completed}</h2>
          <small>{analytics.completionRate}% completion rate</small>
        </div>

        <div className="panel reports-stat">
          <span>Active / Pending</span>
          <h2>{loading ? "…" : analytics.pending}</h2>
          <small>Require follow-up</small>
        </div>
      </section>

      <section className="reports-main-grid">
        <div className="panel reports-list-panel">
          <div className="reports-section-heading">
            <h2>Popular Services</h2>
            <span className="reports-small-label">Live booking counts</span>
          </div>
          {analytics.popularServices.length === 0 ? (
            <p className="muted">No service bookings recorded for this period.</p>
          ) : (
            analytics.popularServices.map((service) => (
              <div className="reports-service" key={service.name}>
                <div className="reports-service-info">
                  <span>{service.name}</span>
                  <strong>{service.count}</strong>
                </div>
                <div className="reports-progress-track">
                  <div className="reports-progress" style={{ width: `${service.percent}%` }} />
                </div>
              </div>
            ))
          )}
        </div>

        <div className="panel reports-completion-panel">
          <h2>Booking Completion</h2>
          <p className="muted">Current selected period</p>

          <div
            className="reports-donut"
            style={{
              background: `conic-gradient(#16a36a ${analytics.completionRate}%, #e9edf2 0)`,
            }}
          >
            <div>
              <strong>{analytics.completionRate}%</strong>
              <span>Completed</span>
            </div>
          </div>

          <div className="reports-legend">
            <span><i className="legend-completed" /> Completed</span>
            <strong>{analytics.completed}</strong>
            <span><i className="legend-pending" /> Active / Pending</span>
            <strong>{analytics.pending}</strong>
          </div>
        </div>
      </section>

      <section className="panel reports-list-panel">
        <div className="reports-section-heading">
          <h2>Technician Workload</h2>
          <span className="reports-small-label">Live service records</span>
        </div>

        <div className="reports-tech-table">
          <div className="reports-tech-row reports-tech-header">
            <span>Technician</span>
            <span>Jobs Assigned</span>
          </div>
          {analytics.techPerformance.length === 0 ? (
            <p className="muted">No technician records found for this period.</p>
          ) : (
            analytics.techPerformance.map((tech) => (
              <div className="reports-tech-row" key={tech.name}>
                <strong>{tech.name}</strong>
                <span>{tech.jobs}</span>
              </div>
            ))
          )}
        </div>
      </section>
    </div>
  );
}
