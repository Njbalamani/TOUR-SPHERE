import { useMemo, useState } from "react";
import { DestinationCard } from "../components/cards";
import { EmptyState, ErrorBox, Pagination, Spinner } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import type { DestinationSummary } from "../lib/types";

export default function DestinationsPage() {
  const [search, setSearch] = useState("");
  const [appliedSearch, setAppliedSearch] = useState("");
  const [categoryId, setCategoryId] = useState<number | "">("");
  const [page, setPage] = useState(0);
  const [nearby, setNearby] = useState<DestinationSummary[] | null>(null);
  const [geoError, setGeoError] = useState<string | null>(null);

  const categories = useApi(() => api.categories(), []);
  const destinations = useApi(
    () =>
      api.destinations({
        q: appliedSearch,
        categoryId: categoryId === "" ? undefined : categoryId,
        page,
        size: 12,
      }),
    [appliedSearch, categoryId, page],
  );

  const results = useMemo<DestinationSummary[]>(
    () => (nearby ? nearby : destinations.data?.content ?? []),
    [nearby, destinations.data],
  );

  const submitSearch = (event: React.FormEvent) => {
    event.preventDefault();
    setNearby(null);
    setPage(0);
    setAppliedSearch(search.trim());
  };

  const useMyLocation = () => {
    setGeoError(null);
    if (!navigator.geolocation) {
      setGeoError("Geolocation is not available in this browser.");
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (position) => {
        api
          .nearbyDestinations(position.coords.latitude, position.coords.longitude)
          .then((data) => setNearby(data.map((item) => ({ ...item.destination, distanceKm: item.distanceKm }))))
          .catch((err: Error) => setGeoError(err.message));
      },
      () => setGeoError("Unable to retrieve your location."),
    );
  };

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Destinations</h1>
          <p className="muted">Search by place, filter by category, or find what&apos;s near you.</p>
        </div>
      </div>

      <form className="toolbar" onSubmit={submitSearch}>
        <input
          className="input grow"
          placeholder="Search destinations…"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
        <select
          className="input"
          value={categoryId}
          onChange={(event) => {
            setNearby(null);
            setPage(0);
            setCategoryId(event.target.value === "" ? "" : Number(event.target.value));
          }}
        >
          <option value="">All categories</option>
          {categories.data?.map((category) => (
            <option key={category.id} value={category.id}>
              {category.name}
            </option>
          ))}
        </select>
        <button type="submit" className="btn btn-primary">
          Search
        </button>
        <button type="button" className="btn btn-ghost" onClick={useMyLocation}>
          📍 Near me
        </button>
      </form>

      {geoError ? <ErrorBox message={geoError} /> : null}
      {nearby ? (
        <div className="row-gap between">
          <span className="muted">Showing destinations near your location</span>
          <button type="button" className="btn btn-ghost" onClick={() => setNearby(null)}>
            Clear
          </button>
        </div>
      ) : null}

      {destinations.loading && !nearby ? <Spinner label="Loading destinations…" /> : null}
      {destinations.error && !nearby ? <ErrorBox message={destinations.error} /> : null}

      {results.length === 0 && !destinations.loading ? (
        <EmptyState title="No destinations found">Try a different search or category.</EmptyState>
      ) : null}

      <div className="grid grid-3">
        {results.map((destination) => (
          <DestinationCard key={destination.id} destination={destination} />
        ))}
      </div>

      {!nearby && destinations.data ? (
        <Pagination page={destinations.data.page} totalPages={destinations.data.totalPages} onChange={setPage} />
      ) : null}
    </div>
  );
}
