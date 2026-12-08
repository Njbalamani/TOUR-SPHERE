import { useMemo } from "react";
import { useParams } from "react-router-dom";
import { Badge, EmptyState, ErrorBox, Spinner, statusTone } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { currency, formatDate, formatTime, labelize } from "../lib/format";

export default function SharedItineraryPage() {
  const { token = "" } = useParams();
  const itinerary = useApi(() => api.sharedItinerary(token), [token]);

  const grouped = useMemo(() => {
    const groups = new Map<number, typeof items>();
    const items = itinerary.data?.items ?? [];
    for (const item of items) {
      const list = groups.get(item.dayNumber) ?? [];
      list.push(item);
      groups.set(item.dayNumber, list);
    }
    return Array.from(groups.entries()).sort((a, b) => a[0] - b[0]);
  }, [itinerary.data]);

  if (itinerary.loading) {
    return <Spinner label="Loading shared itinerary…" />;
  }
  if (itinerary.error || !itinerary.data) {
    return <ErrorBox message={itinerary.error || "Shared itinerary not found"} />;
  }

  const { summary, notes } = itinerary.data;

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <div className="row-gap">
            <Badge tone={statusTone(summary.status)}>{labelize(summary.status)}</Badge>
            <Badge tone="green">Shared</Badge>
          </div>
          <h1>{summary.title}</h1>
          <p className="muted">
            {summary.destinationName ? `📍 ${summary.destinationName} · ` : ""}
            📅 {formatDate(summary.startDate)} – {formatDate(summary.endDate)}
          </p>
        </div>
      </div>
      {notes ? <p className="muted">{notes}</p> : null}
      {grouped.length === 0 ? <EmptyState title="This itinerary has no items yet" /> : null}
      {grouped.map(([day, items]) => (
        <section key={day} className="day-block">
          <h2>Day {day}</h2>
          <div className="stack">
            {items.map((item) => (
              <div key={item.id} className="card pad item-row">
                <div className="row-gap">
                  <Badge tone="violet">{labelize(item.type)}</Badge>
                  <strong className="item-title">{item.title}</strong>
                </div>
                {item.startTime || item.endTime ? (
                  <span className="muted">
                    🕒 {formatTime(item.startTime)} – {formatTime(item.endTime)}
                  </span>
                ) : null}
                {item.notes ? <p className="muted">{item.notes}</p> : null}
                {item.estimatedCost ? <span className="muted">💶 {currency(item.estimatedCost, "EUR")}</span> : null}
              </div>
            ))}
          </div>
        </section>
      ))}
    </div>
  );
}
