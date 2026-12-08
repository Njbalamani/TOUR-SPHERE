import { useState } from "react";
import { GuideCard } from "../components/cards";
import { EmptyState, ErrorBox, Spinner } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";

export default function GuidesPage() {
  const [search, setSearch] = useState("");
  const [appliedSearch, setAppliedSearch] = useState("");
  const guides = useApi(() => api.guides({ q: appliedSearch }), [appliedSearch]);

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Local guides</h1>
          <p className="muted">Verified, multilingual guides across every destination.</p>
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
          placeholder="Search guides by name or specialty…"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
        <button type="submit" className="btn btn-primary">
          Search
        </button>
      </form>

      {guides.loading ? <Spinner label="Loading guides…" /> : null}
      {guides.error ? <ErrorBox message={guides.error} /> : null}
      {guides.data && guides.data.length === 0 ? <EmptyState title="No guides found" /> : null}

      <div className="grid grid-3">
        {guides.data?.map((guide) => (
          <GuideCard key={guide.id} guide={guide} />
        ))}
      </div>
    </div>
  );
}
