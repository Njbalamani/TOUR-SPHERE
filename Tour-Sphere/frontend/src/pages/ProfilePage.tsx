import { Link } from "react-router-dom";
import { Badge } from "../components/ui";
import { useAuth } from "../context/AuthContext";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { formatDate, labelize } from "../lib/format";

export default function ProfilePage() {
  const { user } = useAuth();
  const reviews = useApi(() => api.myReviews(), []);
  const guides = useApi(() => api.myGuides(), []);
  const businesses = useApi(() => api.myBusinesses(), []);

  if (!user) {
    return null;
  }

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>{user.fullName}</h1>
          <p className="muted">{user.email}</p>
          <div className="row-gap">
            {user.roles.map((role) => (
              <Badge key={role} tone="blue">
                {labelize(role)}
              </Badge>
            ))}
          </div>
        </div>
      </div>

      <section className="section">
        <div className="section-head">
          <h2>Account details</h2>
        </div>
        <div className="card pad">
          <dl className="contact-list">
            <dt>Email</dt>
            <dd>{user.email}</dd>
            <dt>Phone</dt>
            <dd>{user.phone || "—"}</dd>
            <dt>Member since</dt>
            <dd>{formatDate(user.createdAt)}</dd>
            <dt>Status</dt>
            <dd>{user.enabled ? "Active" : "Disabled"}</dd>
          </dl>
        </div>
      </section>

      {guides.data && guides.data.length > 0 ? (
        <section className="section">
          <div className="section-head">
            <h2>My guide profiles</h2>
          </div>
          <div className="stack">
            {guides.data.map((guide) => (
              <Link key={guide.id} to={`/guides/${guide.id}`} className="card pad itinerary-row">
                <strong>{guide.displayName}</strong>
                <span className="muted">{guide.destinationName || "—"}</span>
              </Link>
            ))}
          </div>
        </section>
      ) : null}

      {businesses.data && businesses.data.length > 0 ? (
        <section className="section">
          <div className="section-head">
            <h2>My businesses</h2>
          </div>
          <div className="stack">
            {businesses.data.map((business) => (
              <Link key={business.id} to={`/businesses/${business.id}`} className="card pad itinerary-row">
                <strong>{business.name}</strong>
                <span className="muted">{labelize(business.type)}</span>
              </Link>
            ))}
          </div>
        </section>
      ) : null}

      <section className="section">
        <div className="section-head">
          <h2>My reviews</h2>
        </div>
        {reviews.data && reviews.data.length === 0 ? <p className="muted">You haven&apos;t written any reviews yet.</p> : null}
        <div className="stack">
          {reviews.data?.map((review) => (
            <div key={review.id} className="card pad">
              <div className="row-gap between">
                <strong>{review.title || "Review"}</strong>
                <Badge tone="amber">{review.rating}★</Badge>
              </div>
              <p className="muted">{review.comment}</p>
              <span className="muted tiny">
                {labelize(review.targetType)} · {formatDate(review.createdAt)}
              </span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
