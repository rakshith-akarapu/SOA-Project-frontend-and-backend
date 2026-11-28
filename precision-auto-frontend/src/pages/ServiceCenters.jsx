import { useEffect, useMemo, useState } from "react";
import { api } from "../api/api";
import "../App.css";

const emptyForm = { name: "", city: "", address: "" };

export default function ServiceCenters({ canManage = false }) {
  const [centers, setCenters] = useState([]);
  const [search, setSearch] = useState("");
  const [cityFilter, setCityFilter] = useState("All");
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(emptyForm);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api.centers.list()
      .then((data) => {
        if (active) setCenters(data);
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
    if (!showForm) return;
    const onKeyDown = (event) => {
      if (event.key === "Escape") setShowForm(false);
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [showForm]);
  const cities = [...new Set(centers.map((center) => center.city))];
  const filteredCenters = useMemo(() => centers.filter((center) => {
    const text = `${center.name} ${center.city} ${center.address}`.toLowerCase();
    return text.includes(search.toLowerCase()) && (cityFilter === "All" || center.city === cityFilter);
  }), [centers, search, cityFilter]);
  const activeCount = centers.filter((center) => center.active).length;

  async function addCenter(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    try {
      const created = await api.centers.create({ ...form, active: true });
      setCenters((current) => [...current, created]);
      setForm(emptyForm);
      setShowForm(false);
    } catch (saveError) {
      setError(saveError.message);
    } finally {
      setSaving(false);
    }
  }

  async function toggleCenter(center) {
    setError("");
    try {
      const updated = await api.centers.update(center.id, { ...center, active: !center.active });
      setCenters((current) => current.map((item) => item.id === updated.id ? updated : item));
    } catch (updateError) {
      setError(updateError.message);
    }
  }

  return (
    <div className="feature-page">
      <div className="feature-heading">
        <div><p className="eyebrow">FLEET OPERATIONS / LOCATIONS</p><h1>Service Centers</h1><p className="muted">Manage service locations and their operating status.</p></div>
        {canManage && <button className="primary-button" onClick={() => setShowForm(true)}>＋ Add Service Center</button>}
      </div>
      {error && <p className="inline-notice" role="alert">{error}</p>}
      <div className="booking-stats">
        <div className="feature-stat"><span>Total centers</span><strong>{centers.length}</strong></div>
        <div className="feature-stat"><span>Active centers</span><strong>{activeCount}</strong></div>
        <div className="feature-stat"><span>Inactive centers</span><strong>{centers.length - activeCount}</strong></div>
      </div>
      <section className="panel centers-panel">
        <div className="bookings-toolbar">
          <div><h3>All Service Locations</h3><p>Search and manage registered centers.</p></div>
          <div className="booking-controls">
            <input className="table-search" aria-label="Search service centers" placeholder="Search centers..." value={search} onChange={(event) => setSearch(event.target.value)} />
            <select className="status-filter" aria-label="Filter service centers by city" value={cityFilter} onChange={(event) => setCityFilter(event.target.value)}>
              <option value="All">All Cities</option>{cities.map((city) => <option key={city}>{city}</option>)}
            </select>
          </div>
        </div>
        {loading ? <div className="empty-state">Loading service centers…</div> : (
          <div className="center-grid">
            {filteredCenters.map((center, index) => (
              <article className="center-card" key={center.id}>
                <div className={`center-card-banner banner-${index % 4}`}>
                  <span className="center-building">▤</span>
                  <span className={`center-status ${center.active ? "is-active" : "is-inactive"}`}><i />{center.active ? "Active" : "Inactive"}</span>
                </div>
                <div className="center-card-body">
                  <span className="center-id">SC-{String(center.id).padStart(3, "0")}</span>
                  <h3>{center.name}</h3>
                  <p className="center-address"><span>⌖</span>{center.address}</p>
                  <div className="center-card-meta"><div><span>City</span><strong>{center.city}</strong></div></div>
                  {canManage && <button className={center.active ? "center-toggle" : "center-toggle activate"} onClick={() => toggleCenter(center)}>{center.active ? "Deactivate center" : "Activate center"}</button>}
                </div>
              </article>
            ))}
          </div>
        )}
        {!loading && filteredCenters.length === 0 && <div className="empty-state">No service centers match your search.</div>}
        <div className="table-footer">Showing {filteredCenters.length} of {centers.length} service centers<span>Live data · Service Center Service</span></div>
      </section>
      {showForm && (
        <div className="modal-backdrop" onClick={() => setShowForm(false)}>
          <section className="booking-modal" role="dialog" aria-modal="true" aria-labelledby="center-modal-title" onClick={(event) => event.stopPropagation()}>
            <div className="modal-heading"><div><p className="eyebrow">LOCATION MANAGEMENT</p><h2 id="center-modal-title">Add Service Center</h2></div><button className="modal-close" onClick={() => setShowForm(false)} aria-label="Close form">×</button></div>
            <form onSubmit={addCenter}>
              <label>Center name<input required value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} /></label>
              <label>City<input required value={form.city} onChange={(event) => setForm({ ...form, city: event.target.value })} /></label>
              <label>Full address<input required value={form.address} onChange={(event) => setForm({ ...form, address: event.target.value })} /></label>
              <div className="modal-actions"><button type="button" className="secondary-button" onClick={() => setShowForm(false)}>Cancel</button><button type="submit" className="primary-button" disabled={saving}>{saving ? "Saving…" : "Add Center"}</button></div>
            </form>
          </section>
        </div>
      )}
    </div>
  );
}
