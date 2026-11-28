import { useEffect, useState } from "react";
import { api } from "../api/api";

export default function ServiceRecords() {
  const [records, setRecords] = useState([]);
  const [search, setSearch] = useState("");
  const [selectedRecord, setSelectedRecord] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api.records.list().then((data) => {
      if (active) setRecords(data);
    }).catch((loadError) => {
      if (active) setError(loadError.message);
    }).finally(() => {
      if (active) setLoading(false);
    });
    return () => { active = false; };
  }, []);

  useEffect(() => {
    if (!selectedRecord) return;
    const onKeyDown = (event) => {
      if (event.key === "Escape") setSelectedRecord(null);
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [selectedRecord]);

  const term = search.toLowerCase();
  const filteredRecords = records.filter((record) =>
    `${record.id} ${record.bookingId} ${record.vehicleId} ${record.technicianName} ${record.serviceDetails} ${record.serviceDate}`
      .toLowerCase().includes(term));
  const vehicleCount = new Set(records.map((record) => record.vehicleId)).size;
  const technicianCount = new Set(records.map((record) => record.technicianName)).size;

  return (
    <div className="records-page">
      <section className="page-heading"><div><p className="eyebrow">VEHICLE MAINTENANCE</p><h1>Service Records</h1><p className="muted">Service records created from confirmed bookings.</p></div></section>
      {error && <p className="inline-notice" role="alert">{error}</p>}
      <section className="records-stats">
        <div className="panel records-stat"><span>Total Records</span><h2>{records.length}</h2><small>Records in the database</small></div>
        <div className="panel records-stat"><span>Vehicles Serviced</span><h2>{vehicleCount}</h2><small>Distinct vehicle IDs</small></div>
        <div className="panel records-stat"><span>Technicians</span><h2>{technicianCount}</h2><small>Distinct assigned technicians</small></div>
      </section>
      <section className="panel records-panel">
        <div className="records-toolbar"><div><h2>Maintenance History</h2><p className="muted">Search records by vehicle, booking, technician, or service.</p></div><div className="records-filters"><input aria-label="Search service records" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search service records..." /></div></div>
        <div className="records-table-wrap">
          <table className="records-table">
            <thead><tr><th>Record ID</th><th>Vehicle ID</th><th>Booking ID</th><th>Service</th><th>Technician</th><th>Date</th><th>Details</th></tr></thead>
            <tbody>
              {loading && <tr><td colSpan="7" className="records-empty">Loading service records…</td></tr>}
              {!loading && filteredRecords.map((record) => (
                <tr key={record.id}><td><strong>{record.id}</strong></td><td>{record.vehicleId}</td><td>{record.bookingId}</td><td>{record.serviceDetails}</td><td>{record.technicianName}</td><td>{record.serviceDate}</td><td><button className="records-details-button" onClick={() => setSelectedRecord(record)}>View</button></td></tr>
              ))}
              {!loading && filteredRecords.length === 0 && <tr><td colSpan="7" className="records-empty">No service records found.</td></tr>}
            </tbody>
          </table>
        </div>
        <div className="table-footer">Showing {filteredRecords.length} of {records.length} records<span>Live data · Record Service</span></div>
      </section>
      {selectedRecord && (
        <div className="records-modal-overlay" onClick={() => setSelectedRecord(null)}>
          <section className="records-modal" role="dialog" aria-modal="true" aria-labelledby="record-details-title" onClick={(event) => event.stopPropagation()}>
            <div className="records-modal-heading"><div><p className="eyebrow">SERVICE DETAILS</p><h2 id="record-details-title">Record #{selectedRecord.id}</h2></div><button className="records-close" aria-label="Close details" onClick={() => setSelectedRecord(null)}>×</button></div>
            <div className="records-detail-grid">
              <div><small>Vehicle ID</small><strong>{selectedRecord.vehicleId}</strong></div><div><small>Booking ID</small><strong>{selectedRecord.bookingId}</strong></div>
              <div><small>Service</small><strong>{selectedRecord.serviceDetails}</strong></div><div><small>Technician</small><strong>{selectedRecord.technicianName}</strong></div>
              <div><small>Service Date</small><strong>{selectedRecord.serviceDate}</strong></div>
            </div>
            <button className="primary-button records-modal-done" onClick={() => setSelectedRecord(null)}>Close Details</button>
          </section>
        </div>
      )}
    </div>
  );
}
