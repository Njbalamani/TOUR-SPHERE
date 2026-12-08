import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Badge, EmptyState, ErrorBox, Spinner, statusTone } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { currency, formatDate, labelize } from "../lib/format";

export default function ItinerariesPage() {
  const navigate = useNavigate();
  const itineraries = useApi(() => api.itineraries(), []);
  const destinations = useApi(() => api.destinations({ size: 100 }), []);

  const [title, setTitle] = useState("");
  const [destinationId, setDestinationId] = useState<number | "">("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [notes, setNotes] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const create = async (event: React.FormEvent) => {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const created = await api.createItinerary({
        title,
        destinationId: destinationId === "" ? null : destinationId,
        startDate: startDate || null,
        endDate: endDate || null,
        notes: notes || null,
      });
      navigate(`/itineraries/${created.summary.id}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not create itinerary");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>My itineraries</h1>
          <p className="muted">Plan multi-day trips and share them with friends.</p>
        </div>
      </div>

      <div className="two-col">
        <section>
          {itineraries.loading ? <Spinner label="Loading itineraries…" /> : null}
          {itineraries.error ? <ErrorBox message={itineraries.error} /> : null}
          {itineraries.data && itineraries.data.length === 0 ? (
            <EmptyState title="No itineraries yet">Create your first trip using the form.</EmptyState>
          ) : null}
          <div className="stack">
            {itineraries.data?.map((itinerary) => (
              <Link key={itinerary.id} to={`/itineraries/${itinerary.id}`} className="card pad itinerary-row">
                <div className="row-gap between">
                  <h3>{itinerary.title}</h3>
                  <Badge tone={statusTone(itinerary.status)}>{labelize(itinerary.status)}</Badge>
                </div>
                <div className="card-meta">
                  {itinerary.destinationName ? <span>📍 {itinerary.destinationName}</span> : null}
                  <span>
                    📅 {formatDate(itinerary.startDate)} – {formatDate(itinerary.endDate)}
                  </span>
                  <span>🧩 {itinerary.itemCount} items</span>
                  {itinerary.totalBudget ? <span>💶 {currency(itinerary.totalBudget, "EUR")}</span> : null}
                  {itinerary.shared ? <span>🔗 Shared</span> : null}
                </div>
              </Link>
            ))}
          </div>
        </section>

        <aside className="card form">
          <h3>Create a new itinerary</h3>
          {error ? <ErrorBox message={error} /> : null}
          <form onSubmit={create}>
            <label className="field">
              <span className="field-label">Title</span>
              <input
                className="input"
                required
                maxLength={180}
                value={title}
                onChange={(event) => setTitle(event.target.value)}
              />
            </label>
            <label className="field">
              <span className="field-label">Destination (optional)</span>
              <select
                className="input"
                value={destinationId}
                onChange={(event) => setDestinationId(event.target.value === "" ? "" : Number(event.target.value))}
              >
                <option value="">No destination</option>
                {destinations.data?.content.map((destination) => (
                  <option key={destination.id} value={destination.id}>
                    {destination.name}
                  </option>
                ))}
              </select>
            </label>
            <div className="field-row">
              <label className="field">
                <span className="field-label">Start date</span>
                <input type="date" className="input" value={startDate} onChange={(event) => setStartDate(event.target.value)} />
              </label>
              <label className="field">
                <span className="field-label">End date</span>
                <input type="date" className="input" value={endDate} onChange={(event) => setEndDate(event.target.value)} />
              </label>
            </div>
            <label className="field">
              <span className="field-label">Notes</span>
              <textarea
                className="input"
                rows={2}
                maxLength={2000}
                value={notes}
                onChange={(event) => setNotes(event.target.value)}
              />
            </label>
            <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
              {busy ? "Creating…" : "Create itinerary"}
            </button>
          </form>
        </aside>
      </div>
    </div>
  );
}
