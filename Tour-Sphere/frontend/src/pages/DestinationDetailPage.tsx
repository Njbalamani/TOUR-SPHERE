import { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import Reviews from "../components/Reviews";
import { Badge, ErrorBox, Spinner, StarRating } from "../components/ui";
import { useAuth } from "../context/AuthContext";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { formatDate } from "../lib/format";

export default function DestinationDetailPage() {
  const { slug = "" } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const destination = useApi(() => api.destination(slug), [slug]);
  const [creating, setCreating] = useState(false);
  const [actionError, setActionError] = useState<string | null>(null);

  if (destination.loading) {
    return <Spinner label="Loading destination…" />;
  }
  if (destination.error || !destination.data) {
    return <ErrorBox message={destination.error || "Destination not found"} />;
  }

  const d = destination.data;

  const addToItinerary = async () => {
    setCreating(true);
    setActionError(null);
    try {
      const itinerary = await api.createItinerary({
        title: `Trip to ${d.name}`,
        destinationId: d.id,
        startDate: null,
        endDate: null,
        notes: d.summary,
      });
      navigate(`/itineraries/${itinerary.summary.id}`);
    } catch (err) {
      setActionError(err instanceof Error ? err.message : "Could not create itinerary");
    } finally {
      setCreating(false);
    }
  };

  const similar = useApi(() => (isAuthenticated ? api.similar(d.id, 3) : Promise.resolve([])), [d.id, isAuthenticated]);

  return (
    <div className="page">
      <div className="detail-hero" style={{ backgroundImage: `url(${d.heroImageUrl || ""})` }}>
        <div className="detail-hero-overlay">
          <div className="row-gap">
            {d.category ? <Badge tone="blue">{d.category.name}</Badge> : null}
            {d.featured ? <Badge tone="violet">Featured</Badge> : null}
            {d.sampleData ? <Badge>Sample data</Badge> : null}
          </div>
          <h1>{d.name}</h1>
          <p className="muted">
            📍 {[d.address, d.region, d.country].filter(Boolean).join(", ") || "—"}
          </p>
          <StarRating value={d.averageRating} />
          {isAuthenticated ? (
            <div className="row-gap">
              <button type="button" className="btn btn-primary" onClick={addToItinerary} disabled={creating}>
                {creating ? "Creating…" : "Add to itinerary"}
              </button>
            </div>
          ) : (
            <Link to="/login" className="btn btn-primary">
              Sign in to plan a trip
            </Link>
          )}
          {actionError ? <ErrorBox message={actionError} /> : null}
        </div>
      </div>

      <section className="section prose-grid">
        <div>
          <h2>About</h2>
          <p>{d.description || d.summary}</p>
          {d.history ? (
            <>
              <h3>History</h3>
              <p>{d.history}</p>
            </>
          ) : null}
        </div>
        <aside className="card info-card">
          <h3>Visitor info</h3>
          <dl>
            <dt>Best season</dt>
            <dd>{d.bestSeason || "—"}</dd>
            <dt>Operating hours</dt>
            <dd>{d.operatingHours || "—"}</dd>
            <dt>Accessibility</dt>
            <dd>{d.accessibilityInfo || "—"}</dd>
            <dt>Seasonality</dt>
            <dd>{d.seasonalInfo || "—"}</dd>
            <dt>Coordinates</dt>
            <dd>
              {d.latitude?.toFixed(4)}, {d.longitude?.toFixed(4)}
            </dd>
          </dl>
        </aside>
      </section>

      {d.images.length > 0 ? (
        <section className="section">
          <div className="section-head">
            <h2>Gallery</h2>
          </div>
          <div className="gallery">
            {d.images.map((image) => (
              <figure key={image.id}>
                <img src={image.url} alt={image.caption || d.name} loading="lazy" />
                {image.caption ? <figcaption className="muted">{image.caption}</figcaption> : null}
              </figure>
            ))}
          </div>
        </section>
      ) : null}

      {d.attractions.length > 0 ? (
        <section className="section">
          <div className="section-head">
            <h2>Attractions</h2>
          </div>
          <div className="grid grid-2">
            {d.attractions.map((attraction) => (
              <div key={attraction.id} className="card pad">
                <div className="row-gap between">
                  <h3>{attraction.name}</h3>
                  {attraction.familyFriendly ? <Badge tone="green">Family friendly</Badge> : null}
                </div>
                <p className="muted">{attraction.description}</p>
                <div className="card-meta">
                  {attraction.category ? <span>🏷 {attraction.category}</span> : null}
                  <span>🎟 {attraction.entryFee ? `${attraction.entryFee}` : "Free"}</span>
                  {attraction.openingHours ? <span>🕒 {attraction.openingHours}</span> : null}
                </div>
              </div>
            ))}
          </div>
        </section>
      ) : null}

      {d.facilities.length > 0 ? (
        <section className="section">
          <div className="section-head">
            <h2>Facilities</h2>
          </div>
          <div className="chip-row">
            {d.facilities.map((facility) => (
              <span key={facility.id} className="chip">
                {facility.wheelchairAccessible ? "♿ " : "• "}
                {facility.name}
              </span>
            ))}
          </div>
        </section>
      ) : null}

      {isAuthenticated && similar.data && similar.data.length > 0 ? (
        <section className="section">
          <div className="section-head">
            <h2>You may also like</h2>
          </div>
          <div className="grid grid-3">
            {similar.data.map((item) => (
              <Link key={item.destinationId} to={`/destinations/${item.slug}`} className="card entity-card">
                <img className="card-img" src={item.heroImageUrl || ""} alt={item.name} loading="lazy" />
                <div className="card-body">
                  <h3>{item.name}</h3>
                  <p className="muted clamp-2">{item.reasons[0]}</p>
                  <StarRating value={item.averageRating} />
                </div>
              </Link>
            ))}
          </div>
        </section>
      ) : null}

      <Reviews targetType="DESTINATION" targetId={d.id} />
      <p className="muted tiny">Listed since {formatDate(new Date().toISOString())} · Sample dataset</p>
    </div>
  );
}
