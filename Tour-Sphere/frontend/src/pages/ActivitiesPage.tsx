import { useState } from "react";
import { ActivityCard } from "../components/cards";
import { EmptyState, ErrorBox, Spinner } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";

export default function ActivitiesPage() {
  const [search, setSearch] = useState("");
  const [appliedSearch, setAppliedSearch] = useState("");
  const activities = useApi(() => api.activities({ q: appliedSearch }), [appliedSearch]);

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Activities</h1>
          <p className="muted">Tours, hikes, workshops and experiences led by locals.</p>
        </div>
      </div>

      <form
        className="toolbar"
        onSubmit={(event) => {
          event.preventDefault();
          setAppliedSearch(search.trim());
        }}
      >
        <input
          className="input grow"
          placeholder="Search activities…"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
        <button type="submit" className="btn btn-primary">
          Search
        </button>
      </form>

      {activities.loading ? <Spinner label="Loading activities…" /> : null}
      {activities.error ? <ErrorBox message={activities.error} /> : null}
      {activities.data && activities.data.length === 0 ? <EmptyState title="No activities found" /> : null}

      <div className="grid grid-3">
        {activities.data?.map((activity) => (
          <ActivityCard key={activity.id} activity={activity} />
        ))}
      </div>
    </div>
  );
}
