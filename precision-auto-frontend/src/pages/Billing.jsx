import { useEffect, useState } from "react";
import { api } from "../api/api";
import { useAuth } from "../context/useAuth";

export default function Billing() {
  const { user } = useAuth();
  const isAdmin = user?.role === "ADMIN";
  const [invoices, setInvoices] = useState([]);
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("All");
  const [selectedInvoice, setSelectedInvoice] = useState(null);
  const [payingId, setPayingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api.invoices.list()
      .then((data) => {
        if (active) setInvoices(data);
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
    if (!selectedInvoice) return;
    const onKeyDown = (event) => {
      if (event.key === "Escape") setSelectedInvoice(null);
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [selectedInvoice]);

  const totalBilled = invoices.reduce((sum, invoice) => sum + Number(invoice.amount || 0), 0);
  const paidInvoices = invoices.filter((invoice) => invoice.status === "PAID");
  const paidAmount = paidInvoices.reduce((sum, invoice) => sum + Number(invoice.amount || 0), 0);
  const outstandingInvoices = invoices.filter((invoice) => invoice.status !== "PAID");
  const outstandingAmount = outstandingInvoices.reduce((sum, invoice) => sum + Number(invoice.amount || 0), 0);
  const term = search.toLowerCase();
  const filteredInvoices = invoices.filter((invoice) => {
    const matchesText = `${invoice.id} ${invoice.bookingId} ${invoice.vehicleId} ${invoice.status}`.toLowerCase().includes(term);
    return matchesText && (statusFilter === "All" || invoice.status === statusFilter);
  });

  async function markPaid(invoice) {
    setError("");
    setPayingId(invoice.id);
    try {
      const updated = await api.invoices.pay(invoice.id);
      setInvoices((current) => current.map((item) => (item.id === updated.id ? updated : item)));
      if (selectedInvoice?.id === updated.id) {
        setSelectedInvoice(updated);
      }
    } catch (payError) {
      setError(payError.message);
    } finally {
      setPayingId(null);
    }
  }

  function downloadInvoice(invoice) {
    const content = [
      "PRECISIONAUTO CARE",
      "SERVICE INVOICE",
      "------------------------------",
      `Invoice ID: ${invoice.id}`,
      `Booking ID: ${invoice.bookingId}`,
      `Vehicle ID: ${invoice.vehicleId}`,
      `Date: ${invoice.invoiceDate}`,
      `Amount: Rs. ${invoice.amount}`,
      `Payment Status: ${invoice.status}`,
      "------------------------------",
      "Thank you for choosing PrecisionAuto Care.",
    ].join("\n");
    const url = URL.createObjectURL(new Blob([content], { type: "text/plain;charset=utf-8" }));
    const link = document.createElement("a");
    link.href = url;
    link.download = `INV-${invoice.id}.txt`;
    link.click();
    URL.revokeObjectURL(url);
  }

  return (
    <div className="billing-page">
      <section className="page-heading">
        <div>
          <p className="eyebrow">FINANCIAL MANAGEMENT</p>
          <h1>Billing &amp; Invoices</h1>
          <p className="muted">Track billed amounts and record invoice payments.</p>
        </div>
      </section>
      {error && <p className="inline-notice" role="alert">{error}</p>}
      <section className="billing-stats">
        <div className="panel billing-stat"><span>Total Billed</span><h2>₹{totalBilled.toLocaleString("en-IN")}</h2><small>{invoices.length} invoices</small></div>
        <div className="panel billing-stat"><span>Payments Received</span><h2>₹{paidAmount.toLocaleString("en-IN")}</h2><small>{paidInvoices.length} paid invoices</small></div>
        <div className="panel billing-stat"><span>Outstanding</span><h2>₹{outstandingAmount.toLocaleString("en-IN")}</h2><small>{outstandingInvoices.length} not marked paid</small></div>
        <div className="panel billing-stat"><span>Collection Rate</span><h2>{totalBilled === 0 ? 0 : Math.round((paidAmount / totalBilled) * 100)}%</h2><small>Amount collected against billed value</small></div>
      </section>
      <section className="panel billing-panel">
        <div className="billing-toolbar">
          <div>
            <h2>Invoice Register</h2>
            <p className="muted">Live invoices from the Billing Service.</p>
          </div>
          <div className="billing-filters">
            <input aria-label="Search invoices" placeholder="Search invoices..." value={search} onChange={(event) => setSearch(event.target.value)} />
            <select aria-label="Filter invoices by payment status" value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>
              <option value="All">All Payments</option>
              {[...new Set(invoices.map((invoice) => invoice.status))].map((status) => (
                <option key={status} value={status}>{status}</option>
              ))}
            </select>
          </div>
        </div>
        <div className="billing-table-wrap">
          <table className="billing-table">
            <thead><tr><th>Invoice</th><th>Booking ID</th><th>Vehicle ID</th><th>Date</th><th>Amount</th><th>Payment</th><th>Actions</th></tr></thead>
            <tbody>
              {loading && <tr><td colSpan="7" className="billing-empty">Loading invoices…</td></tr>}
              {!loading && filteredInvoices.map((invoice) => (
                <tr key={invoice.id}>
                  <td><strong>INV-{invoice.id}</strong></td>
                  <td>{invoice.bookingId}</td>
                  <td>{invoice.vehicleId}</td>
                  <td>{invoice.invoiceDate}</td>
                  <td><strong>₹{Number(invoice.amount).toLocaleString("en-IN")}</strong></td>
                  <td><span className={`billing-status ${invoice.status === "PAID" ? "billing-paid" : "billing-unpaid"}`}>{invoice.status}</span></td>
                  <td>
                    <div className="billing-actions">
                      <button className="billing-action-button" onClick={() => setSelectedInvoice(invoice)}>View</button>
                      <button className="billing-action-button" onClick={() => downloadInvoice(invoice)}>Export</button>
                      {isAdmin && invoice.status !== "PAID" && (
                        <button
                          className="billing-action-button"
                          disabled={payingId === invoice.id}
                          onClick={() => markPaid(invoice)}
                        >
                          {payingId === invoice.id ? "Paying…" : "Mark Paid"}
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
              {!loading && !filteredInvoices.length && <tr><td colSpan="7" className="billing-empty">No invoices found.</td></tr>}
            </tbody>
          </table>
        </div>
      </section>
      {selectedInvoice && (
        <div className="billing-modal-overlay" onClick={() => setSelectedInvoice(null)}>
          <section className="billing-modal" role="dialog" aria-modal="true" aria-labelledby="invoice-details-title" onClick={(event) => event.stopPropagation()}>
            <div className="billing-modal-heading">
              <div><p className="eyebrow">INVOICE DETAILS</p><h2 id="invoice-details-title">INV-{selectedInvoice.id}</h2></div>
              <button className="billing-close" aria-label="Close invoice details" onClick={() => setSelectedInvoice(null)}>×</button>
            </div>
            <div className="billing-invoice-brand"><strong>PRECISIONAUTO CARE</strong><span>Automotive Service Invoice</span></div>
            <div className="billing-invoice-details">
              <div><small>Booking ID</small><strong>{selectedInvoice.bookingId}</strong></div>
              <div><small>Vehicle ID</small><strong>{selectedInvoice.vehicleId}</strong></div>
              <div><small>Invoice Date</small><strong>{selectedInvoice.invoiceDate}</strong></div>
              <div><small>Payment Status</small><strong>{selectedInvoice.status}</strong></div>
            </div>
            <div className="billing-total"><span>Total Amount</span><strong>₹{Number(selectedInvoice.amount).toLocaleString("en-IN")}</strong></div>
            <div className="billing-modal-actions">
              <button className="secondary-button" onClick={() => setSelectedInvoice(null)}>Close</button>
              {isAdmin && selectedInvoice.status !== "PAID" && (
                <button
                  className="secondary-button"
                  disabled={payingId === selectedInvoice.id}
                  onClick={() => markPaid(selectedInvoice)}
                >
                  {payingId === selectedInvoice.id ? "Paying…" : "Mark Paid"}
                </button>
              )}
              <button className="primary-button" onClick={() => downloadInvoice(selectedInvoice)}>Export Invoice</button>
            </div>
          </section>
        </div>
      )}
    </div>
  );
}
