import { useEffect, useMemo, useState } from "react";
import { api } from "../api/api";

export default function Technicians() {
  const [technicians, setTechnicians] = useState([]);
  const [centers, setCenters] = useState([]);
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("All");
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState({ name: "", specialization: "", serviceCenterId: "" });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    Promise.all([api.technicians.list(), api.centers.list()])
      .then(([technicianData, centerData]) => {
        if (!active) return;
        setTechnicians(technicianData);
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

  useEffect(() => {
    if (!showModal) return;
    const onKeyDown = (event) => {
      if (event.key === "Escape") setShowModal(false);
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [showModal]);

  const centerNames = useMemo(
    () => new Map(centers.map((center) => [center.id, center.name])),
    [centers],
  );
  const availableCount = technicians.filter((technician) => technician.available).length;
  const filteredTechnicians = technicians.filter((technician) => {
    const center = centerNames.get(technician.serviceCenterId) || "";
    const matchesSearch = `${technician.name} ${technician.specialization} ${center}`
      .toLowerCase().includes(search.toLowerCase());
    const matchesStatus = statusFilter === "All"
      || (statusFilter === "Available" ? technician.available : !technician.available);
    return matchesSearch && matchesStatus;
  });

  async function addTechnician(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    try {
      const created = await api.technicians.create({
        name: form.name.trim(),
        specialization: form.specialization.trim(),
        serviceCenterId: Number(form.serviceCenterId),
        available: true,
      });
      setTechnicians((current) => [...current, created]);
      setForm({ name: "", specialization: "", serviceCenterId: "" });
      setShowModal(false);
    } catch (saveError) {
      setError(saveError.message);
    } finally {
      setSaving(false);
    }
  }

  async function updateAvailability(technician, available) {
    setError("");
    try {
      const updated = await api.technicians.setAvailability(technician.id, available);
      setTechnicians((current) => current.map((item) => item.id === updated.id ? updated : item));
    } catch (updateError) {
      setError(updateError.message);
    }
  }

  return (
    <div className="tech-page">
      <section className="page-heading">
        <div>
          <p className="eyebrow">WORKFORCE MANAGEMENT</p>
          <h1>Technicians</h1>
          <p className="muted">Manage technician skills, assignments and availability.</p>
        </div>
        <button className="primary-button" onClick={() => setShowModal(true)} disabled={!centers.length}>
          + Add Technician
        </button>
      </section>

      {error && <p className="inline-notice" role="alert">{error}</p>}

      <section className="tech-stats">
        <div className="panel tech-stat"><span>Total Technicians</span><h2>{technicians.length}</h2><small>Loaded from the booking service</small></div>
        <div className="panel tech-stat"><span>Available</span><h2>{availableCount}</h2><small>Ready for assignments</small></div>
        <div className="panel tech-stat"><span>Unavailable</span><h2>{technicians.length - availableCount}</h2><small>Not currently available</small></div>
      </section>

      <section className="panel tech-directory">
        <div className="tech-toolbar">
          <div><h2>Technician Directory</h2><p className="muted">View and manage the service team.</p></div>
          <div className="tech-filters">
            <input aria-label="Search technicians" placeholder="Search technicians..." value={search} onChange={(event) => setSearch(event.target.value)} />
            <select aria-label="Filter technicians by availability" value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>
              <option value="All">All Availability</option>
              <option value="Available">Available</option>
              <option value="Unavailable">Unavailable</option>
            </select>
          </div>
        </div>

        <div className="tech-table-wrap">
          <table className="tech-table">
            <thead><tr><th>Technician</th><th>Specialization</th><th>Service Center</th><th>Status</th><th>Update Availability</th></tr></thead>
            <tbody>
              {loading && <tr><td colSpan="5" className="tech-empty">Loading technicians…</td></tr>}
              {!loading && filteredTechnicians.map((technician) => (
                <tr key={technician.id}>
                  <td><div className="tech-person"><div className="tech-avatar">{technician.name.charAt(0)}</div><strong>{technician.name}</strong></div></td>
                  <td>{technician.specialization}</td>
                  <td>{centerNames.get(technician.serviceCenterId) || `Center #${technician.serviceCenterId}`}</td>
                  <td><span className={`tech-status ${technician.available ? "tech-available" : "tech-busy"}`}>{technician.available ? "Available" : "Unavailable"}</span></td>
                  <td><select className="tech-status-select" aria-label={`Availability for ${technician.name}`} value={technician.available ? "Available" : "Unavailable"} onChange={(event) => updateAvailability(technician, event.target.value === "Available")}><option>Available</option><option>Unavailable</option></select></td>
                </tr>
              ))}
              {!loading && !filteredTechnicians.length && <tr><td colSpan="5" className="tech-empty">No technicians found.</td></tr>}
            </tbody>
          </table>
        </div>
      </section>

      {showModal && (
        <div className="tech-modal-overlay">
          <form className="tech-modal" onSubmit={addTechnician}>
            <h2>Add Technician</h2>
            <p className="muted">New technician details are saved to the booking service.</p>
            <label htmlFor="technician-name">Full Name</label>
            <input id="technician-name" required value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} />
            <label htmlFor="technician-specialization">Specialization</label>
            <input id="technician-specialization" required value={form.specialization} onChange={(event) => setForm({ ...form, specialization: event.target.value })} />
            <label htmlFor="technician-center">Service Center</label>
            <select id="technician-center" required value={form.serviceCenterId} onChange={(event) => setForm({ ...form, serviceCenterId: event.target.value })}>
              <option value="">Select a center</option>
              {centers.map((center) => <option key={center.id} value={center.id}>{center.name} · {center.city}</option>)}
            </select>
            <div className="tech-modal-actions">
              <button type="button" className="secondary-button" onClick={() => setShowModal(false)}>Cancel</button>
              <button type="submit" className="primary-button" disabled={saving}>{saving ? "Saving…" : "Save Technician"}</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
