import { Badge, ErrorBox, Spinner, Stat, statusTone } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { currency, formatDate, labelize } from "../lib/format";
import type { BookingTrendPoint } from "../lib/types";

function TrendChart({ points }: { points: BookingTrendPoint[] }) {
  if (points.length === 0) {
    return <p className="muted">No booking data yet.</p>;
  }
  const max = Math.max(...points.map((point) => point.count), 1);
  return (
    <div className="bar-chart">
      {points.map((point) => (
        <div key={point.date} className="bar-col" title={`${point.date}: ${point.count}`}>
          <div className="bar" style={{ height: `${(point.count / max) * 100}%` }} />
          <span className="bar-label">{point.date.slice(5)}</span>
        </div>
      ))}
    </div>
  );
}

export default function DashboardPage() {
  const overview = useApi(() => api.overview(), []);
  const capacity = useApi(() => api.capacity(), []);
  const sustainability = useApi(() => api.sustainability(), []);

  if (overview.loading) {
    return <Spinner label="Loading dashboard…" />;
  }
  if (overview.error || !overview.data) {
    return <ErrorBox message={overview.error || "Unable to load dashboard"} />;
  }

  const data = overview.data;

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Operations dashboard</h1>
          <p className="muted">Live platform metrics, visitor flows and sustainability indicators.</p>
        </div>
      </div>

      <section className="stat-grid">
        <Stat label="Destinations" value={data.totalDestinations} />
        <Stat label="Active businesses" value={data.activeBusinesses} />
        <Stat label="Reservations" value={data.totalReservations} hint={`${data.confirmedReservations} confirmed`} />
        <Stat label="Pending" value={data.pendingReservations} />
        <Stat label="Visitors (30d)" value={data.totalVisitors.toLocaleString()} />
        <Stat label="Reviews" value={data.totalReviews} />
        <Stat label="Verified guides" value={data.verifiedGuides} hint={`${data.availableGuides} available`} />
        <Stat label="Published events" value={data.publishedEvents} />
        <Stat label="Confirmed revenue" value={currency(data.confirmedRevenue, "EUR")} />
      </section>

      <div className="two-col">
        <section className="card pad">
          <div className="section-head">
            <h2>Booking trend</h2>
          </div>
          <TrendChart points={data.bookingTrend} />
        </section>

        <section className="card pad">
          <div className="section-head">
            <h2>Popular destinations</h2>
          </div>
          <div className="stack">
            {data.popularDestinations.map((destination) => (
              <div key={destination.id} className="rank-row">
                <img src={destination.heroImageUrl || ""} alt={destination.name} />
                <div>
                  <strong>{destination.name}</strong>
                  <span className="muted">
                    {destination.region || "—"} · {destination.averageRating?.toFixed(1) ?? "—"}★
                  </span>
                </div>
              </div>
            ))}
          </div>
        </section>
      </div>

      <section className="section">
        <div className="section-head">
          <h2>Capacity &amp; crowding</h2>
        </div>
        {capacity.loading ? <Spinner /> : null}
        {capacity.error ? <ErrorBox message={capacity.error} /> : null}
        <div className="grid grid-3">
          {capacity.data?.map((item) => (
            <div key={item.destinationId} className="card pad">
              <div className="row-gap between">
                <h3>{item.destinationName}</h3>
                <Badge tone={statusTone(item.crowdingLevel)}>{labelize(item.crowdingLevel)}</Badge>
              </div>
              <div className="meter">
                <div
                  className={`meter-fill meter-${statusTone(item.crowdingLevel)}`}
                  style={{ width: `${Math.min(100, item.utilizationPct)}%` }}
                />
              </div>
              <p className="muted">
                {item.currentOccupancy.toLocaleString()} / {item.dailyCapacity.toLocaleString()} daily capacity (
                {item.utilizationPct.toFixed(1)}%)
              </p>
              {item.alert ? <Badge tone="red">Alert: threshold {item.thresholdPct}% exceeded</Badge> : null}
            </div>
          ))}
        </div>
      </section>

      <section className="section">
        <div className="section-head">
          <h2>Sustainability (estimated)</h2>
        </div>
        {sustainability.loading ? <Spinner /> : null}
        {sustainability.error ? <ErrorBox message={sustainability.error} /> : null}
        <div className="grid grid-2">
          {sustainability.data?.map((item) => (
            <div key={item.id} className="card pad">
              <div className="row-gap between">
                <h3>{item.destinationName}</h3>
                <Badge tone={item.estimated ? "amber" : "green"}>{item.estimated ? "Estimated" : "Measured"}</Badge>
              </div>
              <div className="card-meta">
                <span>↔ Distribution {item.visitorDistributionIndex?.toFixed(2) ?? "—"}</span>
                <span>⚡ Seasonal {item.seasonalPressureIndex?.toFixed(2) ?? "—"}</span>
                <span>🏛 Facilities {item.publicFacilityUtilizationPct?.toFixed(1) ?? "—"}%</span>
                <span>🏪 Local business {item.localBusinessParticipationPct?.toFixed(1) ?? "—"}%</span>
              </div>
              <span className="muted tiny">{formatDate(item.metricDate)}</span>
            </div>
          ))}
        </div>
      </section>

      <section className="section">
        <div className="section-head">
          <h2>Upcoming events</h2>
        </div>
        <div className="grid grid-3">
          {data.upcomingEvents.map((event) => (
            <div key={event.id} className="card pad">
              <h3>{event.name}</h3>
              <p className="muted">
                {formatDate(event.startDate)} – {formatDate(event.endDate)}
              </p>
              <p className="muted">
                {event.bookedCount ?? 0} / {event.capacity ?? "—"} booked
              </p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
