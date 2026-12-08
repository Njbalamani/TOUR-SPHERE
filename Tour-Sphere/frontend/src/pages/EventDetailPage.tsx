import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import Reviews from "../components/Reviews";
import { Alert, Badge, ErrorBox, Spinner, statusTone } from "../components/ui";
import { useAuth } from "../context/AuthContext";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { currency, formatDate, formatTime, labelize } from "../lib/format";

export default function EventDetailPage() {
  const { id = "" } = useParams();
  const eventId = Number(id);
  const { isAuthenticated } = useAuth();
  const event = useApi(() => api.event(eventId), [eventId]);
  const [guests, setGuests] = useState(1);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  if (event.loading) {
    return <Spinner label="Loading event…" />;
  }
  if (event.error || !event.data) {
    return <ErrorBox message={event.error || "Event not found"} />;
  }

  const e = event.data;

  const book = async () => {
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      await api.createReservation({
        type: "EVENT",
        eventId: e.id,
        destinationId: e.destinationId,
        startDate: e.startDate,
        endDate: e.endDate,
        guests,
        totalAmount: e.ticketPrice ? e.ticketPrice * guests : 0,
        currency: e.currency,
        notes: e.name,
      });
      setMessage(`Reserved ${guests} ticket(s) for ${e.name}.`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not reserve tickets");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="page">
      <div className="detail-hero" style={{ backgroundImage: `url(${e.heroImageUrl || ""})` }}>
        <div className="detail-hero-overlay">
          <div className="row-gap">
            <Badge tone={statusTone(e.status)}>{labelize(e.status)}</Badge>
            {e.category ? <Badge tone="violet">{e.category}</Badge> : null}
          </div>
          <h1>{e.name}</h1>
          <p className="muted">
            📅 {formatDate(e.startDate)} – {formatDate(e.endDate)}
            {e.startTime ? ` · ${formatTime(e.startTime)}–${formatTime(e.endTime)}` : ""}
          </p>
          <p className="muted">📍 {e.venueName || e.destinationName || "—"}</p>
        </div>
      </div>

      {message ? <Alert tone="success">{message}</Alert> : null}
      {error ? <ErrorBox message={error} /> : null}

      <section className="section prose-grid">
        <div>
          <h2>About this event</h2>
          <p>{e.description || "No description provided."}</p>
        </div>
        <aside className="card info-card">
          <h3>Tickets</h3>
          <dl>
            <dt>Price</dt>
            <dd>{e.ticketPrice ? currency(e.ticketPrice, e.currency) : "Free"}</dd>
            <dt>Capacity</dt>
            <dd>{e.capacity ?? "—"}</dd>
            <dt>Booked</dt>
            <dd>{e.bookedCount ?? 0}</dd>
            <dt>Available seats</dt>
            <dd>{e.availableSeats ?? "—"}</dd>
          </dl>
          {isAuthenticated ? (
            <div className="form">
              <label className="field">
                <span className="field-label">Guests</span>
                <input
                  type="number"
                  min={1}
                  className="input"
                  value={guests}
                  onChange={(event) => setGuests(Number(event.target.value))}
                />
              </label>
              <button type="button" className="btn btn-primary" disabled={busy} onClick={book}>
                {busy ? "Reserving…" : "Reserve tickets"}
              </button>
            </div>
          ) : (
            <p className="muted">
              <Link to="/login" className="link">
                Sign in
              </Link>{" "}
              to reserve tickets.
            </p>
          )}
        </aside>
      </section>

      <Reviews targetType="EVENT" targetId={e.id} />
    </div>
  );
}
