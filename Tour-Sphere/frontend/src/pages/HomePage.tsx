import { Link } from "react-router-dom";
import { BusinessCard, DestinationCard, EventCard } from "../components/cards";
import { EmptyState, ErrorBox, Spinner, Stat } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";

export default function HomePage() {
  const overview = useApi(() => api.publicOverview(), []);
  const featured = useApi(() => api.featuredDestinations(), []);
  const events = useApi(() => api.upcomingEvents(), []);
  const businesses = useApi(() => api.topBusinesses(), []);

  return (
    <div className="page">
      <section className="hero">
        <div className="hero-content">
          <span className="eyebrow">Tourism intelligence &amp; destination operations</span>
          <h1>Discover, plan and manage tourism — in one place.</h1>
          <p className="hero-lead">
            Explore destinations, book local experiences, build itineraries with AI-assisted suggestions, and
            monitor visitor flows and sustainability across every place you care about.
          </p>
          <div className="row-gap">
            <Link to="/destinations" className="btn btn-primary btn-lg">
              Explore destinations
            </Link>
            <Link to="/recommendations" className="btn btn-ghost btn-lg">
              Get personalized picks
            </Link>
          </div>
        </div>
        <div className="hero-stats">
          {overview.data ? (
            <>
              <Stat label="Destinations" value={overview.data.destinations} />
              <Stat label="Local businesses" value={overview.data.businesses} />
              <Stat label="Upcoming events" value={overview.data.events} />
              <Stat label="Verified guides" value={overview.data.guides} />
            </>
          ) : (
            <Spinner label="Loading live stats" />
          )}
        </div>
      </section>

      <section className="section">
        <div className="section-head">
          <h2>Featured destinations</h2>
          <Link to="/destinations" className="link">
            View all →
          </Link>
        </div>
        {featured.loading ? <Spinner /> : null}
        {featured.error ? <ErrorBox message={featured.error} /> : null}
        {featured.data && featured.data.length === 0 ? <EmptyState title="No featured destinations yet" /> : null}
        <div className="grid grid-3">
          {featured.data?.slice(0, 6).map((destination) => (
            <DestinationCard key={destination.id} destination={destination} />
          ))}
        </div>
      </section>

      <section className="section">
        <div className="section-head">
          <h2>Upcoming events</h2>
          <Link to="/events" className="link">
            View all →
          </Link>
        </div>
        {events.loading ? <Spinner /> : null}
        {events.error ? <ErrorBox message={events.error} /> : null}
        {events.data && events.data.length === 0 ? <EmptyState title="No upcoming events" /> : null}
        <div className="grid grid-3">
          {events.data?.slice(0, 3).map((event) => (
            <EventCard key={event.id} event={event} />
          ))}
        </div>
      </section>

      <section className="section">
        <div className="section-head">
          <h2>Top-rated local businesses</h2>
          <Link to="/businesses" className="link">
            View all →
          </Link>
        </div>
        {businesses.loading ? <Spinner /> : null}
        {businesses.error ? <ErrorBox message={businesses.error} /> : null}
        {businesses.data && businesses.data.length === 0 ? <EmptyState title="No businesses listed yet" /> : null}
        <div className="grid grid-3">
          {businesses.data?.slice(0, 3).map((business) => (
            <BusinessCard key={business.id} business={business} />
          ))}
        </div>
      </section>
    </div>
  );
}
