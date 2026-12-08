import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { RecommendationCard } from "../components/cards";
import { Alert, EmptyState, ErrorBox, Spinner } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import type { RecommendationItem, RecommendationResponse } from "../lib/types";

function parseList(value: string): string[] {
  return value
    .split(",")
    .map((item) => item.trim())
    .filter((item) => item.length > 0);
}

export default function RecommendationsPage() {
  const navigate = useNavigate();
  const categories = useApi(() => api.categories(), []);

  const [interests, setInterests] = useState("hiking, culture, food");
  const [activities, setActivities] = useState("Hiking, Food");
  const [budget, setBudget] = useState("");
  const [durationDays, setDurationDays] = useState("");
  const [region, setRegion] = useState("");
  const [categoryId, setCategoryId] = useState<number | "">("");
  const [limit, setLimit] = useState(6);

  const [result, setResult] = useState<RecommendationResponse | null>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const response = await api.recommend({
        interests: parseList(interests),
        preferredActivities: parseList(activities),
        budget: budget ? Number(budget) : null,
        durationDays: durationDays ? Number(durationDays) : null,
        preferredRegion: region || null,
        preferredCategoryId: categoryId === "" ? null : categoryId,
        limit,
      });
      setResult(response);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not generate recommendations");
    } finally {
      setBusy(false);
    }
  };

  const createItinerary = async (item: RecommendationItem) => {
    try {
      const created = await api.createItinerary({
        title: `Trip to ${item.name}`,
        destinationId: item.destinationId,
        startDate: null,
        endDate: null,
        notes: null,
      });
      navigate(`/itineraries/${created.summary.id}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not create itinerary");
    }
  };

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Recommendations for you</h1>
          <p className="muted">Tell us what you enjoy and we&apos;ll match destinations using content similarity.</p>
        </div>
      </div>

      <div className="two-col">
        <aside className="card form">
          <h3>Your preferences</h3>
          {error ? <ErrorBox message={error} /> : null}
          <form onSubmit={submit}>
            <label className="field">
              <span className="field-label">Interests</span>
              <input className="input" value={interests} onChange={(event) => setInterests(event.target.value)} />
              <span className="field-hint">Comma-separated, e.g. hiking, culture</span>
            </label>
            <label className="field">
              <span className="field-label">Preferred activities</span>
              <input className="input" value={activities} onChange={(event) => setActivities(event.target.value)} />
            </label>
            <div className="field-row">
              <label className="field">
                <span className="field-label">Budget</span>
                <input
                  type="number"
                  min={0}
                  className="input"
                  value={budget}
                  onChange={(event) => setBudget(event.target.value)}
                />
              </label>
              <label className="field">
                <span className="field-label">Duration (days)</span>
                <input
                  type="number"
                  min={1}
                  className="input"
                  value={durationDays}
                  onChange={(event) => setDurationDays(event.target.value)}
                />
              </label>
            </div>
            <label className="field">
              <span className="field-label">Preferred region</span>
              <input className="input" value={region} onChange={(event) => setRegion(event.target.value)} />
            </label>
            <label className="field">
              <span className="field-label">Category</span>
              <select
                className="input"
                value={categoryId}
                onChange={(event) => setCategoryId(event.target.value === "" ? "" : Number(event.target.value))}
              >
                <option value="">Any category</option>
                {categories.data?.map((category) => (
                  <option key={category.id} value={category.id}>
                    {category.name}
                  </option>
                ))}
              </select>
            </label>
            <label className="field">
              <span className="field-label">Number of results</span>
              <input
                type="number"
                min={1}
                max={24}
                className="input"
                value={limit}
                onChange={(event) => setLimit(Number(event.target.value))}
              />
            </label>
            <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
              {busy ? "Finding matches…" : "Get recommendations"}
            </button>
          </form>
        </aside>

        <section>
          {busy ? <Spinner label="Crunching recommendations…" /> : null}
          {result ? (
            <Alert tone="info">
              Generated by <strong>{result.modelVersion}</strong> via <strong>{result.source}</strong> on{" "}
              {new Date(result.generatedAt).toLocaleString()}.
            </Alert>
          ) : null}
          {result && result.items.length === 0 ? (
            <EmptyState title="No matches">Try broadening your interests.</EmptyState>
          ) : null}
          {!result && !busy ? (
            <EmptyState title="No recommendations yet">Fill in your preferences and generate suggestions.</EmptyState>
          ) : null}
          <div className="grid grid-2">
            {result?.items.map((item) => (
              <RecommendationCard key={item.destinationId} item={item} onCreateItinerary={createItinerary} />
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}
