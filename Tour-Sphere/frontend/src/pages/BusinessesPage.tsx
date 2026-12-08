import { useState } from "react";
import { BusinessCard } from "../components/cards";
import { EmptyState, ErrorBox, Pagination, Spinner } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { labelize } from "../lib/format";

const TYPES = ["HOTEL", "GUEST_HOUSE", "TRAVEL_AGENCY", "TOUR_OPERATOR", "GUIDE_SERVICE", "TRANSPORTATION", "EXPERIENCE_PROVIDER"];

export default function BusinessesPage() {
  const [search, setSearch] = useState("");
  const [appliedSearch, setAppliedSearch] = useState("");
  const [type, setType] = useState("");
  const [page, setPage] = useState(0);

  const businesses = useApi(
    () =>
      api.businesses({
        q: appliedSearch,
        type: type || undefined,
        page,
        size: 12,
      }),
    [appliedSearch, type, page],
  );

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Local businesses</h1>
          <p className="muted">Verified hotels, agencies, operators and experience providers.</p>
        </div>
      </div>

      <form
        className="toolbar"
        onSubmit={(event) => {
          event.preventDefault();
          setPage(0);
          setAppliedSearch(search.trim());
        }}
      >
        <input
          className="input grow"
          placeholder="Search businesses…"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
        <select
          className="input"
          value={type}
          onChange={(event) => {
            setPage(0);
            setType(event.target.value);
          }}
        >
          <option value="">All types</option>
          {TYPES.map((value) => (
            <option key={value} value={value}>
              {labelize(value)}
            </option>
          ))}
        </select>
        <button type="submit" className="btn btn-primary">
          Search
        </button>
      </form>

      {businesses.loading ? <Spinner label="Loading businesses…" /> : null}
      {businesses.error ? <ErrorBox message={businesses.error} /> : null}
      {businesses.data && businesses.data.content.length === 0 ? (
        <EmptyState title="No businesses found">Try a different search.</EmptyState>
      ) : null}

      <div className="grid grid-3">
        {businesses.data?.content.map((business) => (
          <BusinessCard key={business.id} business={business} />
        ))}
      </div>

      {businesses.data ? (
        <Pagination page={businesses.data.page} totalPages={businesses.data.totalPages} onChange={setPage} />
      ) : null}
    </div>
  );
}
