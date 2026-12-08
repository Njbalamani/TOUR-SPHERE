import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import Reviews from "../components/Reviews";
import { Alert, Badge, EmptyState, ErrorBox, Spinner, StarRating, statusTone } from "../components/ui";
import { useAuth } from "../context/AuthContext";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { currency, labelize, todayISO } from "../lib/format";

export default function BusinessDetailPage() {
  const { id = "" } = useParams();
  const businessId = Number(id);
  const { isAuthenticated } = useAuth();
  const business = useApi(() => api.business(businessId), [businessId]);

  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [requestMessage, setRequestMessage] = useState("");
  const [partySize, setPartySize] = useState(2);
  const [desiredDate, setDesiredDate] = useState(todayISO(1));

  if (business.loading) {
    return <Spinner label="Loading business…" />;
  }
  if (business.error || !business.data) {
    return <ErrorBox message={business.error || "Business not found"} />;
  }

  const b = business.data;

  const reserve = async (payload: Record<string, unknown>, confirmation: string) => {
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      await api.createReservation({ businessId: b.id, guests: 2, ...payload });
      setMessage(confirmation);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not create reservation");
    } finally {
      setBusy(false);
    }
  };

  const sendRequest = async (event: React.FormEvent) => {
    event.preventDefault();
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      await api.createBookingRequest({
        businessId: b.id,
        message: requestMessage,
        desiredDate,
        partySize,
        budget: null,
      });
      setMessage("Booking request sent. The business will respond soon.");
      setRequestMessage("");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not send booking request");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="page">
      <div className="detail-hero" style={{ backgroundImage: `url(${b.heroImageUrl || ""})` }}>
        <div className="detail-hero-overlay">
          <div className="row-gap">
            <Badge tone="blue">{labelize(b.type)}</Badge>
            <Badge tone={statusTone(b.verificationStatus)}>{labelize(b.verificationStatus)}</Badge>
          </div>
          <h1>{b.name}</h1>
          <p className="muted">📍 {[b.address, b.region].filter(Boolean).join(", ") || "—"}</p>
          <StarRating value={b.averageRating} />
          {b.website ? (
            <a className="link" href={b.website} target="_blank" rel="noreferrer">
              Visit website ↗
            </a>
          ) : null}
        </div>
      </div>

      {message ? <Alert tone="success">{message}</Alert> : null}
      {error ? <ErrorBox message={error} /> : null}

      <section className="section prose-grid">
        <div>
          <h2>About</h2>
          <p>{b.description || "No description provided."}</p>
          <dl className="contact-list">
            {b.email ? (
              <>
                <dt>Email</dt>
                <dd>{b.email}</dd>
              </>
            ) : null}
            {b.phone ? (
              <>
                <dt>Phone</dt>
                <dd>{b.phone}</dd>
              </>
            ) : null}
            {b.destinationName ? (
              <>
                <dt>Destination</dt>
                <dd>{b.destinationName}</dd>
              </>
            ) : null}
          </dl>
        </div>
        <aside className="card info-card">
          <h3>Send a booking request</h3>
          {isAuthenticated ? (
            <form className="form" onSubmit={sendRequest}>
              <label className="field">
                <span className="field-label">Message</span>
                <textarea
                  className="input"
                  rows={3}
                  required
                  value={requestMessage}
                  onChange={(event) => setRequestMessage(event.target.value)}
                  maxLength={1000}
                />
              </label>
              <label className="field">
                <span className="field-label">Desired date</span>
                <input
                  type="date"
                  className="input"
                  value={desiredDate}
                  onChange={(event) => setDesiredDate(event.target.value)}
                />
              </label>
              <label className="field">
                <span className="field-label">Party size</span>
                <input
                  type="number"
                  min={1}
                  className="input"
                  value={partySize}
                  onChange={(event) => setPartySize(Number(event.target.value))}
                />
              </label>
              <button type="submit" className="btn btn-primary" disabled={busy}>
                {busy ? "Sending…" : "Send request"}
              </button>
            </form>
          ) : (
            <p className="muted">
              <Link to="/login" className="link">
                Sign in
              </Link>{" "}
              to contact this business.
            </p>
          )}
        </aside>
      </section>

      <section className="section">
        <div className="section-head">
          <h2>Services</h2>
        </div>
        {b.services.length === 0 ? <EmptyState title="No services listed" /> : null}
        <div className="grid grid-2">
          {b.services.map((service) => (
            <div key={service.id} className="card pad">
              <div className="row-gap between">
                <h3>{service.name}</h3>
                <span className="price">{currency(service.priceAmount, service.currency)}</span>
              </div>
              <p className="muted">{service.description}</p>
              <div className="card-meta">
                {service.category ? <span>🏷 {service.category}</span> : null}
                {service.durationMinutes ? <span>⏱ {service.durationMinutes} min</span> : null}
                {service.capacity ? <span>👥 up to {service.capacity}</span> : null}
                <span>{service.available ? "✅ Available" : "⛔ Unavailable"}</span>
              </div>
              {isAuthenticated ? (
                <button
                  type="button"
                  className="btn btn-primary"
                  disabled={busy}
                  onClick={() =>
                    reserve(
                      {
                        type: "TOUR",
                        startDate: todayISO(1),
                        totalAmount: service.priceAmount,
                        currency: service.currency,
                        notes: service.name,
                      },
                      `Reservation created for ${service.name}.`,
                    )
                  }
                >
                  Reserve
                </button>
              ) : (
                <Link to="/login" className="btn btn-ghost">
                  Sign in to reserve
                </Link>
              )}
            </div>
          ))}
        </div>
      </section>

      <section className="section">
        <div className="section-head">
          <h2>Accommodation</h2>
        </div>
        {b.accommodations.length === 0 ? <EmptyState title="No rooms listed" /> : null}
        <div className="grid grid-2">
          {b.accommodations.map((room) => (
            <div key={room.id} className="card pad">
              <div className="row-gap between">
                <h3>{room.name}</h3>
                <span className="price">{currency(room.pricePerNight, room.currency)}</span>
              </div>
              <div className="card-meta">
                {room.roomType ? <span>🛏 {room.roomType}</span> : null}
                {room.maxGuests ? <span>👥 {room.maxGuests} guests</span> : null}
                {room.totalRooms ? <span>🏨 {room.totalRooms} rooms</span> : null}
              </div>
              {room.amenities ? <p className="muted">Amenities: {room.amenities}</p> : null}
              {isAuthenticated ? (
                <button
                  type="button"
                  className="btn btn-primary"
                  disabled={busy}
                  onClick={() =>
                    reserve(
                      {
                        type: "ACCOMMODATION",
                        accommodationId: room.id,
                        startDate: todayISO(1),
                        endDate: todayISO(2),
                        totalAmount: room.pricePerNight,
                        currency: room.currency,
                        notes: room.name,
                      },
                      `Room booked: ${room.name}.`,
                    )
                  }
                >
                  Book room
                </button>
              ) : (
                <Link to="/login" className="btn btn-ghost">
                  Sign in to book
                </Link>
              )}
            </div>
          ))}
        </div>
      </section>

      <Reviews targetType="BUSINESS" targetId={b.id} />
    </div>
  );
}
