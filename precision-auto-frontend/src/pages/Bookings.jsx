import { useEffect, useMemo, useState } from "react";
import { api } from "../api/api";
import "../App.css";

const emptyForm = { userId: "", vehicleId: "", serviceType: "General Service", serviceCenterId: "", serviceDate: "" };

export default function Bookings() {
  const [bookings, setBookings] = useState([]);
  const [centers, setCenters] = useState([]);
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("All");
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(emptyForm);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    Promise.all([api.bookings.list(), api.centers.list()])
      .then(([bookingData, centerData]) => {
        if (!active) return;
        setBookings(bookingData);
        setCenters(centerData);
      })
      .catch((loadError) => {
        if (active) setError(loadError.message);
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, []);
  const centerNames = useMemo(() => new Map(centers.map((center) => [center.id, center.name])), [centers]);
  const filteredBookings = bookings.filter((booking) => {
    const text = `${booking.id} ${booking.userId} ${booking.vehicleId} ${booking.serviceType} ${centerNames.get(booking.serviceCenterId) || ""} ${booking.status}`.toLowerCase();
    return text.includes(search.toLowerCase()) && (statusFilter === "All" || booking.status === statusFilter);
  });
  const countStatus = (status) => bookings.filter((booking) => booking.status === status).length;

  async function createBooking(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    try {
      const created = await api.bookings.create({
        userId: Number(form.userId),
        vehicleId: Number(form.vehicleId),
        serviceCenterId: Number(form.serviceCenterId),
        serviceDate: form.serviceDate,
        serviceType: form.serviceType,
      });
      setBookings((current) => [created, ...current]);
      setForm(emptyForm);
      setShowForm(false);
    } catch (createError) {
      setError(createError.message);
    } finally {
      setSaving(false);
    }
  }

  async function deleteBooking(booking) {
    if (!window.confirm(`Delete booking ${booking.id}? This action cannot be undone.`)) return;
    setError("");
    try {
      await api.bookings.remove(booking.id);
      setBookings((current) => current.filter((item) => item.id !== booking.id));
    } catch (deleteError) {
      setError(deleteError.message);
    }
  }

  return (
    <div className="feature-page">
      <div className="feature-heading">
        <div><p className="eyebrow">FLEET OPERATIONS / BOOKINGS</p><h1>Bookings</h1><p className="muted">Schedule and track vehicle maintenance appointments.</p></div>
        <button className="primary-button" onClick={() => setShowForm(true)} disabled={!centers.some((center) => center.active)}>＋ New Booking</button>
      </div>
      {error && <p className="inline-notice" role="alert">{error}</p>}
      <div className="booking-stats">
        <div className="feature-stat"><span>All bookings</span><strong>{bookings.length}</strong></div>
        <div className="feature-stat"><span>Confirmed</span><strong>{countStatus("CONFIRMED")}</strong></div>
        <div className="feature-stat"><span>Pending</span><strong>{countStatus("PENDING")}</strong></div>
        <div className="feature-stat"><span>Other status</span><strong>{bookings.length - countStatus("CONFIRMED") - countStatus("PENDING")}</strong></div>
      </div>
      <section className="panel bookings-panel">
        <div className="bookings-toolbar">
          <div><h3>All Appointments</h3><p>Bookings retrieved from the Booking Service.</p></div>
          <div className="booking-controls">
            <input className="table-search" aria-label="Search bookings" placeholder="Search bookings..." value={search} onChange={(event) => setSearch(event.target.value)} />
            <select className="status-filter" aria-label="Filter bookings by status" value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>
              <option value="All">All Statuses</option>{[...new Set(bookings.map((booking) => booking.status))].map((status) => <option key={status} value={status}>{status}</option>)}
            </select>
          </div>
        </div>
        <div className="table-wrap">
          <table className="bookings-table">
            <thead><tr><th>BOOKING ID</th><th>USER ID</th><th>VEHICLE ID</th><th>SERVICE</th><th>SERVICE CENTER</th><th>SERVICE DATE</th><th>STATUS</th><th>ACTION</th></tr></thead>
            <tbody>
              {loading && <tr><td colSpan="8" className="empty-state">Loading bookings…</td></tr>}
              {!loading && filteredBookings.map((booking) => (
                <tr key={booking.id}>
                  <td><span className="booking-id">#{booking.id}</span></td><td>{booking.userId}</td><td>{booking.vehicleId}</td><td>{booking.serviceType}</td>
                  <td>{centerNames.get(booking.serviceCenterId) || `Center #${booking.serviceCenterId}`}</td><td>{booking.serviceDate}</td>
                  <td><span className={`status status-${String(booking.status).toLowerCase().replaceAll(" ", "-")}`}>{booking.status}</span></td>
                  <td><button className="billing-action-button" onClick={() => deleteBooking(booking)}>Delete</button></td>
                </tr>
              ))}
              {!loading && filteredBookings.length === 0 && <tr><td colSpan="8" className="empty-state">No bookings match your search.</td></tr>}
            </tbody>
          </table>
        </div>
        <div className="table-footer">Showing {filteredBookings.length} of {bookings.length} bookings<span>Live data · Booking Service</span></div>
      </section>
      {showForm && (
        <div className="modal-backdrop" onClick={() => setShowForm(false)}>
          <section className="booking-modal" role="dialog" aria-modal="true" aria-labelledby="booking-modal-title" onClick={(event) => event.stopPropagation()}>
            <div className="modal-heading"><div><p className="eyebrow">NEW APPOINTMENT</p><h2 id="booking-modal-title">Create Booking</h2></div><button className="modal-close" onClick={() => setShowForm(false)} aria-label="Close form">×</button></div>
            <p className="muted">The backend expects numeric user and vehicle IDs plus an active service-center ID. It has no user or vehicle lookup APIs; customer names and appointment times are not part of the current booking contract.</p>
            <form onSubmit={createBooking}>
              <label>User ID<input type="number" min="1" required value={form.userId} onChange={(event) => setForm({ ...form, userId: event.target.value })} /></label>
              <label>Vehicle ID<input type="number" min="1" required value={form.vehicleId} onChange={(event) => setForm({ ...form, vehicleId: event.target.value })} /></label>
              <label>Service type<select value={form.serviceType} onChange={(event) => setForm({ ...form, serviceType: event.target.value })}>{["General Service", "Oil Change", "Brake Inspection", "Engine Check", "Tire Rotation", "AC Inspection"].map((service) => <option key={service}>{service}</option>)}</select></label>
              <label>Service center<select required value={form.serviceCenterId} onChange={(event) => setForm({ ...form, serviceCenterId: event.target.value })}><option value="">Select a center</option>{centers.filter((center) => center.active).map((center) => <option key={center.id} value={center.id}>{center.name} · {center.city}</option>)}</select></label>
              <label>Service date<input type="date" required value={form.serviceDate} onChange={(event) => setForm({ ...form, serviceDate: event.target.value })} /></label>
              <div className="modal-actions"><button type="button" className="secondary-button" onClick={() => setShowForm(false)}>Cancel</button><button type="submit" className="primary-button" disabled={saving}>{saving ? "Creating…" : "Create Booking"}</button></div>
            </form>
          </section>
        </div>
      )}
    </div>
  );
}
