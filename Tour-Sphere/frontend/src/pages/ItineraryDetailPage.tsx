import { useMemo, useState } from "react";
import { useParams } from "react-router-dom";
import { Alert, Badge, EmptyState, ErrorBox, Spinner, statusTone } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { currency, formatDate, formatTime, labelize } from "../lib/format";
import type { ItemDto, ItineraryItemType } from "../lib/types";

const ITEM_TYPES: ItineraryItemType[] = ["DESTINATION", "ACTIVITY", "ACCOMMODATION", "MEAL", "TRANSFER", "GUIDE", "EVENT"];

export default function ItineraryDetailPage() {
  const { id = "" } = useParams();
  const itineraryId = Number(id);
  const itinerary = useApi(() => api.itinerary(itineraryId), [itineraryId]);

  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [dayNumber, setDayNumber] = useState(1);
  const [type, setType] = useState<ItineraryItemType>("DESTINATION");
  const [title, setTitle] = useState("");
  const [notes, setNotes] = useState("");
  const [estimatedCost, setEstimatedCost] = useState("");
  const [startTime, setStartTime] = useState("");
  const [endTime, setEndTime] = useState("");

  const grouped = useMemo(() => {
    const groups = new Map<number, ItemDto[]>();
    for (const item of itinerary.data?.items ?? []) {
      const list = groups.get(item.dayNumber) ?? [];
      list.push(item);
      groups.set(item.dayNumber, list);
    }
    return Array.from(groups.entries()).sort((a, b) => a[0] - b[0]);
  }, [itinerary.data]);

  if (itinerary.loading) {
    return <Spinner label="Loading itinerary…" />;
  }
  if (itinerary.error || !itinerary.data) {
    return <ErrorBox message={itinerary.error || "Itinerary not found"} />;
  }

  const detail = itinerary.data;
  const summary = detail.summary;
  const shareUrl = detail.shareToken ? `${window.location.origin}/shared/${detail.shareToken}` : null;

  const run = async (action: () => Promise<unknown>, success: string) => {
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      await action();
      setMessage(success);
      itinerary.reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Action failed");
    } finally {
      setBusy(false);
    }
  };

  const addItem = async (event: React.FormEvent) => {
    event.preventDefault();
    await run(
      () =>
        api.addItineraryItem(itineraryId, {
          dayNumber,
          type,
          title,
          notes: notes || null,
          estimatedCost: estimatedCost ? Number(estimatedCost) : null,
          startTime: startTime || null,
          endTime: endTime || null,
        }),
      "Item added.",
    );
    setTitle("");
    setNotes("");
    setEstimatedCost("");
    setStartTime("");
    setEndTime("");
  };

  const toggleShare = () =>
    run(
      () => (summary.shared ? api.unshareItinerary(itineraryId) : api.shareItinerary(itineraryId)),
      summary.shared ? "Sharing disabled." : "Itinerary is now shared.",
    );

  const exportItinerary = async () => {
    try {
      const blob = await api.exportItinerary(itineraryId);
      const url = URL.createObjectURL(blob);
      const anchor = document.createElement("a");
      anchor.href = url;
      anchor.download = `itinerary-${itineraryId}.md`;
      anchor.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Export failed");
    }
  };

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <div className="row-gap">
            <Badge tone={statusTone(summary.status)}>{labelize(summary.status)}</Badge>
            {summary.shared ? <Badge tone="green">Shared</Badge> : null}
          </div>
          <h1>{summary.title}</h1>
          <p className="muted">
            {summary.destinationName ? `📍 ${summary.destinationName} · ` : ""}
            📅 {formatDate(summary.startDate)} – {formatDate(summary.endDate)}
          </p>
          <div className="card-meta">
            <span>🧩 {summary.itemCount} items</span>
            {summary.totalBudget ? <span>💶 {currency(summary.totalBudget, "EUR")}</span> : null}
            {summary.estimatedDistanceKm ? <span>🧭 {summary.estimatedDistanceKm.toFixed(1)} km</span> : null}
          </div>
        </div>
        <div className="row-gap">
          <button type="button" className="btn btn-ghost" onClick={toggleShare} disabled={busy}>
            {summary.shared ? "Stop sharing" : "Share"}
          </button>
          <button type="button" className="btn btn-ghost" onClick={exportItinerary}>
            Export .md
          </button>
        </div>
      </div>

      {message ? <Alert tone="success">{message}</Alert> : null}
      {error ? <ErrorBox message={error} /> : null}

      {shareUrl ? (
        <Alert tone="info">
          Share link:{" "}
          <code>{shareUrl}</code>{" "}
          <button type="button" className="btn btn-ghost btn-sm" onClick={() => navigator.clipboard?.writeText(shareUrl)}>
            Copy
          </button>
        </Alert>
      ) : null}

      {detail.notes ? <p className="muted">{detail.notes}</p> : null}

      <div className="two-col">
        <section>
          {grouped.length === 0 ? <EmptyState title="No items yet">Add your first activity to this trip.</EmptyState> : null}
          {grouped.map(([day, items]) => (
            <div key={day} className="day-block">
              <h2>Day {day}</h2>
              <div className="stack">
                {items
                  .slice()
                  .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
                  .map((item) => (
                    <div key={item.id} className="card pad item-row">
                      <div className="row-gap between">
                        <div>
                          <Badge tone="violet">{labelize(item.type)}</Badge>
                          <strong className="item-title">{item.title}</strong>
                        </div>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          disabled={busy}
                          onClick={() => run(() => api.deleteItineraryItem(itineraryId, item.id), "Item removed.")}
                        >
                          Remove
                        </button>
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
            </div>
          ))}
        </section>

        <aside className="card form">
          <h3>Add an item</h3>
          <form onSubmit={addItem}>
            <div className="field-row">
              <label className="field">
                <span className="field-label">Day</span>
                <input
                  type="number"
                  min={1}
                  className="input"
                  value={dayNumber}
                  onChange={(event) => setDayNumber(Number(event.target.value))}
                />
              </label>
              <label className="field">
                <span className="field-label">Type</span>
                <select className="input" value={type} onChange={(event) => setType(event.target.value as ItineraryItemType)}>
                  {ITEM_TYPES.map((value) => (
                    <option key={value} value={value}>
                      {labelize(value)}
                    </option>
                  ))}
                </select>
              </label>
            </div>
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
            <div className="field-row">
              <label className="field">
                <span className="field-label">Start time</span>
                <input type="time" className="input" value={startTime} onChange={(event) => setStartTime(event.target.value)} />
              </label>
              <label className="field">
                <span className="field-label">End time</span>
                <input type="time" className="input" value={endTime} onChange={(event) => setEndTime(event.target.value)} />
              </label>
            </div>
            <label className="field">
              <span className="field-label">Estimated cost</span>
              <input
                type="number"
                step="0.01"
                min={0}
                className="input"
                value={estimatedCost}
                onChange={(event) => setEstimatedCost(event.target.value)}
              />
            </label>
            <label className="field">
              <span className="field-label">Notes</span>
              <textarea
                className="input"
                rows={2}
                maxLength={1000}
                value={notes}
                onChange={(event) => setNotes(event.target.value)}
              />
            </label>
            <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
              {busy ? "Adding…" : "Add item"}
            </button>
          </form>
        </aside>
      </div>
    </div>
  );
}
