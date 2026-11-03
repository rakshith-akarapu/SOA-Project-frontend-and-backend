
import { useState } from "react";

const reportData = {
  "Last 7 days": {
    revenue: 42500,
    bookings: 32,
    completed: 25,
    pending: 7,
    trend: [35, 55, 42, 70, 60, 85, 100],
    labels: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"],
  },
  "Last 30 days": {
    revenue: 186500,
    bookings: 142,
    completed: 118,
    pending: 24,
    trend: [40, 52, 45, 65, 55, 78, 100],
    labels: ["Week 1", "Week 2", "Week 3", "Week 4", "Week 5", "Week 6", "Week 7"],
  },
  "Last 90 days": {
    revenue: 524000,
    bookings: 398,
    completed: 342,
    pending: 56,
    trend: [30, 45, 42, 58, 72, 82, 100],
    labels: ["W1", "W2", "W3", "W4", "W5", "W6", "W7"],
  },
};

const services = [
  { name: "General Maintenance", count: 48, percent: 85 },
  { name: "Engine Repair", count: 36, percent: 68 },
  { name: "Oil Change", count: 29, percent: 55 },
  { name: "Brake Inspection", count: 21, percent: 40 },
];

const technicians = [
  { name: "Arjun Kumar", jobs: 32, rating: "4.9/5" },
  { name: "Priya Sharma", jobs: 28, rating: "4.8/5" },
  { name: "Rahul Reddy", jobs: 24, rating: "4.7/5" },
];

export default function Reports() {
  const [period, setPeriod] = useState("Last 7 days");
  const data = reportData[period];

  function exportReport() {
    const rows = [
      ["Metric", "Value"],
      ["Reporting Period", period],
      ["Total Revenue (INR)", data.revenue],
      ["Total Bookings", data.bookings],
      ["Completed Bookings", data.completed],
      ["Pending Bookings", data.pending],
      [],
      ["Popular Services", "Jobs"],
      ...services.map((service) => [service.name, service.count]),
      [],
      ["Technician", "Jobs Completed", "Rating"],
      ...technicians.map((tech) => [tech.name, tech.jobs, tech.rating]),
    ];

    const csv = rows
      .map((row) =>
        row
          .map((cell) => `"${String(cell ?? "").replaceAll('"', '""')}"`)
          .join(",")
      )
      .join("\n");

    const blob = new Blob([csv], {
      type: "text/csv;charset=utf-8;",
    });
    const url = URL.createObjectURL(blob);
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
          <h1>Reports & Analytics</h1>
          <p className="muted">
            Monitor operational performance and service revenue.
          </p>
        </div>

        <div className="reports-heading-actions">
          <select
            value={period}
            onChange={(e) => setPeriod(e.target.value)}
          >
            <option>Last 7 days</option>
            <option>Last 30 days</option>
            <option>Last 90 days</option>
          </select>
          <button className="primary-button" onClick={exportReport}>
            Export CSV
          </button>
        </div>
      </section>

      <section className="reports-stats">
        <div className="panel reports-stat">
          <span>Total Revenue</span>
          <h2>₹{data.revenue.toLocaleString("en-IN")}</h2>
          <small>For {period.toLowerCase()}</small>
        </div>

        <div className="panel reports-stat">
          <span>Total Bookings</span>
          <h2>{data.bookings}</h2>
          <small>Bookings recorded</small>
        </div>

        <div className="panel reports-stat">
          <span>Completed Jobs</span>
          <h2>{data.completed}</h2>
          <small>
            {Math.round((data.completed / data.bookings) * 100)}% completion rate
          </small>
        </div>

        <div className="panel reports-stat">
          <span>Pending Jobs</span>
          <h2>{data.pending}</h2>
          <small>Require follow-up</small>
        </div>
      </section>

      <section className="reports-main-grid">
        <div className="panel reports-chart-panel">
          <div className="reports-section-heading">
            <div>
              <h2>Revenue Trend</h2>
              <p className="muted">Illustrative activity across the selected period</p>
            </div>
            <span className="reports-chart-label">Revenue index</span>
          </div>

          <div className="reports-chart">
            {data.trend.map((value, index) => (
              <div className="reports-bar-column" key={`${period}-${index}`}>
                <strong>{value}</strong>
                <div className="reports-bar-track">
                  <div
                    className="reports-bar"
                    style={{ height: `${value}%` }}
                  />
                </div>
                <span>{data.labels[index]}</span>
              </div>
            ))}
          </div>
        </div>

        <div className="panel reports-completion-panel">
          <h2>Booking Completion</h2>
          <p className="muted">Current selected period</p>

          <div
            className="reports-donut"
            style={{
              background: `conic-gradient(#16a36a ${
                (data.completed / data.bookings) * 100
              }%, #e9edf2 0)`,
            }}
          >
            <div>
              <strong>
                {Math.round((data.completed / data.bookings) * 100)}%
              </strong>
              <span>Completed</span>
            </div>
          </div>

          <div className="reports-legend">
            <span><i className="legend-completed" /> Completed</span>
            <strong>{data.completed}</strong>
            <span><i className="legend-pending" /> Pending</span>
            <strong>{data.pending}</strong>
          </div>
        </div>
      </section>

      <section className="reports-bottom-grid">
        <div className="panel reports-list-panel">
          <div className="reports-section-heading">
            <h2>Popular Services</h2>
            <span className="reports-small-label">Sample job counts</span>
          </div>

          {services.map((service) => (
            <div className="reports-service" key={service.name}>
              <div className="reports-service-info">
                <span>{service.name}</span>
                <strong>{service.count}</strong>
              </div>
              <div className="reports-progress-track">
                <div
                  className="reports-progress"
                  style={{ width: `${service.percent}%` }}
                />
              </div>
            </div>
          ))}
        </div>

        <div className="panel reports-list-panel">
          <div className="reports-section-heading">
            <h2>Technician Performance</h2>
            <span className="reports-small-label">Sample data</span>
          </div>

          <div className="reports-tech-table">
            <div className="reports-tech-row reports-tech-header">
              <span>Technician</span>
              <span>Jobs</span>
              <span>Rating</span>
            </div>

            {technicians.map((tech) => (
              <div className="reports-tech-row" key={tech.name}>
                <strong>{tech.name}</strong>
                <span>{tech.jobs}</span>
                <span className="reports-rating">★ {tech.rating}</span>
              </div>
            ))}
          </div>
        </div>
      </section>

      <p className="reports-disclaimer">
        These are illustrative sample figures, not live database analytics.
      </p>
    </div>
  );
}
