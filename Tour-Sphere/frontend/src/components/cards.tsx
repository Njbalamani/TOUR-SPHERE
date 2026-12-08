import { Link } from "react-router-dom";
import { currency, formatDate, formatTime, labelize } from "../lib/format";
import type {
  ActivityDto,
  BusinessSummary,
  DestinationSummary,
  EventDto,
  GuideSummary,
  RecommendationItem,
} from "../lib/types";
import { Badge, StarRating, statusTone } from "./ui";

const FALLBACK = "https://picsum.photos/seed/toursphere-fallback/800/600";

function Thumb({ src, alt }: { src: string | null | undefined; alt: string }) {
  return <img className="card-img" src={src || FALLBACK} alt={alt} loading="lazy" />;
}

export function DestinationCard({ destination }: { destination: DestinationSummary }) {
  return (
    <Link to={`/destinations/${destination.slug}`} className="card entity-card">
      <Thumb src={destination.heroImageUrl} alt={destination.name} />
      <div className="card-body">
        <div className="card-top">
          <h3>{destination.name}</h3>
          {destination.categoryName ? <Badge tone="blue">{destination.categoryName}</Badge> : null}
        </div>
        <p className="muted clamp-2">{destination.summary}</p>
        <div className="card-meta">
          <span>📍 {[destination.region, destination.country].filter(Boolean).join(", ") || "—"}</span>
          <span>🌤 {destination.bestSeason || "All year"}</span>
          {typeof destination.distanceKm === "number" ? <span>🧭 {destination.distanceKm.toFixed(1)} km</span> : null}
        </div>
        <StarRating value={destination.averageRating} />
      </div>
    </Link>
  );
}

export function BusinessCard({ business }: { business: BusinessSummary }) {
  return (
    <Link to={`/businesses/${business.id}`} className="card entity-card">
      <Thumb src={business.heroImageUrl} alt={business.name} />
      <div className="card-body">
        <div className="card-top">
          <h3>{business.name}</h3>
          <Badge tone={statusTone(business.verificationStatus)}>{labelize(business.verificationStatus)}</Badge>
        </div>
        <p className="muted clamp-2">{business.description}</p>
        <div className="card-meta">
          <span>🏷 {labelize(business.type)}</span>
          <span>📍 {business.region || business.address || "—"}</span>
        </div>
        <StarRating value={business.averageRating} />
      </div>
    </Link>
  );
}

export function GuideCard({ guide }: { guide: GuideSummary }) {
  return (
    <Link to={`/guides/${guide.id}`} className="card entity-card">
      <Thumb src={guide.photoUrl} alt={guide.displayName} />
      <div className="card-body">
        <div className="card-top">
          <h3>{guide.displayName}</h3>
          <Badge tone={statusTone(guide.verificationStatus)}>{labelize(guide.verificationStatus)}</Badge>
        </div>
        <p className="muted clamp-2">{guide.bio}</p>
        <div className="card-meta">
          <span>🗣 {guide.languages.join(", ") || "—"}</span>
          <span>💶 {currency(guide.hourlyRate, guide.currency)}/hr</span>
        </div>
        <StarRating value={guide.averageRating} />
      </div>
    </Link>
  );
}

export function EventCard({ event }: { event: EventDto }) {
  return (
    <Link to={`/events/${event.id}`} className="card entity-card">
      <Thumb src={event.heroImageUrl} alt={event.name} />
      <div className="card-body">
        <div className="card-top">
          <h3>{event.name}</h3>
          <Badge tone={statusTone(event.status)}>{labelize(event.status)}</Badge>
        </div>
        <p className="muted clamp-2">{event.description}</p>
        <div className="card-meta">
          <span>📅 {formatDate(event.startDate)}</span>
          <span>💶 {event.ticketPrice ? currency(event.ticketPrice, event.currency) : "Free"}</span>
          {event.availableSeats !== null && event.availableSeats !== undefined ? (
            <span>🎟 {event.availableSeats} seats</span>
          ) : null}
        </div>
      </div>
    </Link>
  );
}

export function ActivityCard({ activity }: { activity: ActivityDto }) {
  return (
    <article className="card entity-card">
      <Thumb src={activity.imageUrl} alt={activity.name} />
      <div className="card-body">
        <div className="card-top">
          <h3>{activity.name}</h3>
          {activity.category ? <Badge tone="violet">{activity.category}</Badge> : null}
        </div>
        <p className="muted clamp-2">{activity.description}</p>
        <div className="card-meta">
          <span>📍 {activity.destinationName || "—"}</span>
          <span>⏱ {activity.durationMinutes ? `${activity.durationMinutes} min` : "—"}</span>
          <span>💶 {activity.priceAmount ? currency(activity.priceAmount, activity.currency) : "Free"}</span>
          {activity.difficulty ? <span>⛰ {activity.difficulty}</span> : null}
        </div>
      </div>
    </article>
  );
}

export function RecommendationCard({
  item,
  onCreateItinerary,
}: {
  item: RecommendationItem;
  onCreateItinerary?: (item: RecommendationItem) => void;
}) {
  return (
    <article className="card entity-card">
      <Thumb src={item.heroImageUrl} alt={item.name} />
      <div className="card-body">
        <div className="card-top">
          <h3>{item.name}</h3>
          <Badge tone="green">{Math.round(item.score * 100)}% match</Badge>
        </div>
        <div className="card-meta">
          <span>📍 {[item.region, item.country].filter(Boolean).join(", ") || "—"}</span>
          {item.bestSeason ? <span>🌤 {item.bestSeason}</span> : null}
        </div>
        <StarRating value={item.averageRating} />
        <ul className="reasons">
          {item.reasons.map((reason) => (
            <li key={reason}>{reason}</li>
          ))}
        </ul>
        <div className="row-gap">
          <Link className="btn btn-ghost" to={`/destinations/${item.slug}`}>
            View destination
          </Link>
          {onCreateItinerary ? (
            <button type="button" className="btn btn-primary" onClick={() => onCreateItinerary(item)}>
              Add to itinerary
            </button>
          ) : null}
        </div>
      </div>
    </article>
  );
}

export { formatTime };
