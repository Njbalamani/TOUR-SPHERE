import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import Reviews from "../components/Reviews";
import { Alert, Badge, EmptyState, ErrorBox, Spinner, StarRating, statusTone } from "../components/ui";
import { useAuth } from "../context/AuthContext";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { currency, formatDate, formatTime, labelize } from "../lib/format";

export default function GuideDetailPage() {
  const { id = "" } = useParams();
  const guideId = Number(id);
  const { isAuthenticated } = useAuth();
  const guide = useApi(() => api.guide(guideId), [guideId]);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  if (guide.loading) {
    return <Spinner label="Loading guide…" />;
  }
  if (guide.error || !guide.data) {
    return <ErrorBox message={guide.error || "Guide not found"} />;
  }

  const g = guide.data.summary;

  const book = async (date: string) => {
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      await api.createReservation({
        type: "GUIDE",
        guideId: g.id,
        startDate: date,
        guests: 1,
        totalAmount: g.hourlyRate,
        currency: g.currency,
        notes: `Guided tour with ${g.displayName}`,
      });
      setMessage(`Booking request created with ${g.displayName} for ${formatDate(date)}.`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not book guide");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="page">
      <section className="guide-head">
        <img className="guide-photo" src={g.photoUrl || ""} alt={g.displayName} />
        <div>
          <div className="row-gap">
            <Badge tone={statusTone(g.verificationStatus)}>{labelize(g.verificationStatus)}</Badge>
            <Badge tone={g.available ? "green" : "red"}>{g.available ? "Available" : "Unavailable"}</Badge>
          </div>
          <h1>{g.displayName}</h1>
          <p className="muted">{g.bio}</p>
          <div className="chip-row">
            {g.languages.map((language) => (
              <span key={language} className="chip">
                🗣 {language}
              </span>
            ))}
            {g.specializations.map((specialization) => (
              <span key={specialization} className="chip">
                ★ {specialization}
              </span>
            ))}
          </div>
          <div className="card-meta">
            <span>💶 {currency(g.hourlyRate, g.currency)}/hr</span>
            <span>🎓 {g.yearsExperience ?? 0} years experience</span>
            {g.destinationName ? <span>📍 {g.destinationName}</span> : null}
          </div>
          <StarRating value={g.averageRating} />
        </div>
      </section>

      {message ? <Alert tone="success">{message}</Alert> : null}
      {error ? <ErrorBox message={error} /> : null}

      <section className="section">
        <div className="section-head">
          <h2>Availability</h2>
        </div>
        {guide.data.availability.length === 0 ? <EmptyState title="No availability published" /> : null}
        <div className="grid grid-3">
          {guide.data.availability.map((slot) => (
            <div key={slot.id} className="card pad">
              <div className="row-gap between">
                <strong>{formatDate(slot.availableDate)}</strong>
                <Badge tone={slot.available ? "green" : "red"}>{slot.available ? "Open" : "Full"}</Badge>
              </div>
              <p className="muted">
                {formatTime(slot.startTime)} – {formatTime(slot.endTime)}
              </p>
              {slot.note ? <p className="muted tiny">{slot.note}</p> : null}
              {slot.available ? (
                isAuthenticated ? (
                  <button type="button" className="btn btn-primary" disabled={busy} onClick={() => book(slot.availableDate)}>
                    Book this day
                  </button>
                ) : (
                  <Link to="/login" className="btn btn-ghost">
                    Sign in to book
                  </Link>
                )
              ) : null}
            </div>
          ))}
        </div>
      </section>

      <Reviews targetType="GUIDE" targetId={g.id} />
    </div>
  );
}
