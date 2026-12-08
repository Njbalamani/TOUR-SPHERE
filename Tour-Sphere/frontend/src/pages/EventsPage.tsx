import { useState } from "react";
import { EventCard } from "../components/cards";
import { EmptyState, ErrorBox, Spinner } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";

export default function EventsPage() {
  const [status, setStatus] = useState("PUBLISHED");
  const events = useApi(() => api.events({ status: status || undefined }), [status]);

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Events</h1>
          <p className="muted">Festivals, cultural walks, markets and more.</p>
        </div>
      </div>

      <div className="toolbar">
        <select className="input" value={status} onChange={(event) => setStatus(event.target.value)}>
          <option value="PUBLISHED">Published</option>
          <option value="">All statuses</option>
          <option value="DRAFT">Draft</option>
          <option value="CANCELLED">Cancelled</option>
          <option value="COMPLETED">Completed</option>
        </select>
      </div>

      {events.loading ? <Spinner label="Loading events…" /> : null}
      {events.error ? <ErrorBox message={events.error} /> : null}
      {events.data && events.data.length === 0 ? <EmptyState title="No events found" /> : null}

      <div className="grid grid-3">
        {events.data?.map((event) => (
          <EventCard key={event.id} event={event} />
        ))}
      </div>
    </div>
  );
}
