import { useMemo, useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { currency } from "../lib/format";
import type { BudgetResponse, GeneratedItineraryResponse } from "../lib/types";

const INTERESTS = ["nature","culture","history","adventure","food","beach","wildlife","wellness","family","photography"];

export default function PlannerPage() {
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const destinations = useApi(() => api.destinations({ size: 100 }), []);
  const [tab, setTab] = useState<"itinerary" | "budget">("itinerary");

  const [title, setTitle] = useState("My Trip");
  const [destinationId, setDestinationId] = useState<number | "">("");
  const [startDate, setStartDate] = useState("");
  const [days, setDays] = useState(3);
  const [travelers, setTravelers] = useState(2);
  const [budget, setBudget] = useState<number | "">(1500);
  const [pace, setPace] = useState("balanced");
  const [interests, setInterests] = useState<string[]>(["nature", "culture"]);
  const [generating, setGenerating] = useState(false);
  const [genError, setGenError] = useState<string | null>(null);
  const [genResult, setGenResult] = useState<GeneratedItineraryResponse | null>(null);

  const [bTravelers, setBTravelers] = useState(2);
  const [bDays, setBDays] = useState(5);
  const [bNights, setBNights] = useState(4);
  const [bAcc, setBAcc] = useState<number | "">(120);
  const [bTransport, setBTransport] = useState<number | "">(250);
  const [bFood, setBFood] = useState<number | "">(45);
  const [bAct, setBAct] = useState<number | "">(180);
  const [bFees, setBFees] = useState<number | "">(60);
  const [bExtras, setBExtras] = useState<number | "">(100);
  const [bCurrency, setBCurrency] = useState("USD");
  const [bLoading, setBLoading] = useState(false);
  const [bError, setBError] = useState<string | null>(null);
  const [bResult, setBResult] = useState<BudgetResponse | null>(null);

  const destOptions = useMemo(() => destinations.data?.content ?? [], [destinations.data]);

  function toggleInterest(v: string) {
    setInterests((prev) => prev.includes(v) ? prev.filter((x) => x !== v) : [...prev, v]);
  }

  async function onGenerate(e: FormEvent) {
    e.preventDefault();
    if (!destinationId) { setGenError("Select a destination."); return; }
    if (!isAuthenticated) { navigate("/login"); return; }
    setGenerating(true); setGenError(null);
    try {
      const res = await api.generateItinerary({
        title: title || "My Trip",
        destinationId: Number(destinationId),
        startDate: startDate || null,
        days, travelers,
        budget: budget === "" ? null : Number(budget),
        interests, preferredActivities: interests, pace,
      });
      setGenResult(res);
    } catch (err) { setGenError(err instanceof Error ? err.message : "Could not generate itinerary"); }
    finally { setGenerating(false); }
  }

  async function onEstimate(e: FormEvent) {
    e.preventDefault();
    setBLoading(true); setBError(null);
    try {
      const res = await api.estimateBudget({
        travelers: bTravelers, days: bDays, nights: bNights,
        accommodationPerNight: bAcc === "" ? null : Number(bAcc),
        transportTotal: bTransport === "" ? null : Number(bTransport),
        foodPerPersonPerDay: bFood === "" ? null : Number(bFood),
        activitiesTotal: bAct === "" ? null : Number(bAct),
        feesTotal: bFees === "" ? null : Number(bFees),
        extrasTotal: bExtras === "" ? null : Number(bExtras),
        currency: bCurrency,
      });
      setBResult(res);
    } catch (err) { setBError(err instanceof Error ? err.message : "Could not estimate budget"); }
    finally { setBLoading(false); }
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <p className="eyebrow">Plan smarter</p>
          <h1>Trip Planner</h1>
          <p className="muted">Generate a baseline day-wise itinerary from real destination data, and estimate your travel budget with transparent inputs.</p>
        </div>
      </div>

      <div className="tabs">
        <button className={"tab" + (tab === "itinerary" ? " active" : "")} onClick={() => setTab("itinerary")}>AI Itinerary Generator</button>
        <button className={"tab" + (tab === "budget" ? " active" : "")} onClick={() => setTab("budget")}>Budget Planner</button>
      </div>

      {tab === "itinerary" && (
        <div className="planner-grid">
          <form className="card form-card" onSubmit={onGenerate}>
            <h3>Build your itinerary</h3>
            <p className="muted small">Baseline rule-based generator using real activities & attractions (no fabricated ML training claims).</p>
            <label>Trip title<input value={title} onChange={(e) => setTitle(e.target.value)} /></label>
            <label>Destination
              <select value={destinationId} onChange={(e) => setDestinationId(e.target.value ? Number(e.target.value) : "")}>
                <option value="">Select a destination</option>
                {destOptions.map((d) => <option key={d.id} value={d.id}>{d.name}{d.country ? `, ${d.country}` : ""}</option>)}
              </select>
            </label>
            <div className="form-row">
              <label>Start date<input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} /></label>
              <label>Days<input type="number" min={1} max={14} value={days} onChange={(e) => setDays(Number(e.target.value))} /></label>
            </div>
            <div className="form-row">
              <label>Travelers<input type="number" min={1} max={20} value={travelers} onChange={(e) => setTravelers(Number(e.target.value))} /></label>
              <label>Budget (USD)<input type="number" min={0} value={budget} onChange={(e) => setBudget(e.target.value === "" ? "" : Number(e.target.value))} /></label>
            </div>
            <label>Pace
              <select value={pace} onChange={(e) => setPace(e.target.value)}>
                <option value="relaxed">Relaxed</option>
                <option value="balanced">Balanced</option>
                <option value="packed">Packed</option>
              </select>
            </label>
            <div>
              <p className="label">Interests</p>
              <div className="chip-row">
                {INTERESTS.map((i) => (
                  <button type="button" key={i} className={"chip chip-btn" + (interests.includes(i) ? " active" : "")} onClick={() => toggleInterest(i)}>{i}</button>
                ))}
              </div>
            </div>
            {genError && <p className="error-text">{genError}</p>}
            <button className="btn btn-primary" type="submit" disabled={generating}>{generating ? "Generating..." : "Generate itinerary"}</button>
            {!isAuthenticated && <p className="muted small">Sign in to generate and save your itinerary.</p>}
          </form>

          <div className="card">
            <h3>Your generated plan</h3>
            {!genResult && <p className="muted">Your day-wise plan will appear here. It uses real destination activities/attractions and your preferences.</p>}
            {genResult && (
              <div className="stack">
                <div className="result-head">
                  <div>
                    <p className="eyebrow">Saved to My Trips</p>
                    <h4>{genResult.summary.title}</h4>
                    <p className="muted small">{genResult.summary.destinationName} · {genResult.summary.startDate} → {genResult.summary.endDate} · {genResult.summary.itemCount} items</p>
                  </div>
                  <button className="btn btn-secondary" onClick={() => navigate(`/itineraries/${genResult.itineraryId}`)}>Open itinerary</button>
                </div>
                <div className="meta-row">
                  <span className="pill">Budget est. {currency(genResult.summary.totalBudget, "USD")}</span>
                  <span className="pill">Distance {genResult.summary.estimatedDistanceKm ?? 0} km{genResult.summary.distanceApproximate ? " (approx.)" : ""}</span>
                </div>
                <div>
                  <p className="label">How this was built (transparent)</p>
                  <ul className="plain-list">
                    {genResult.explanations.map((x, i) => <li key={i} className="muted small">• {x}</li>)}
                  </ul>
                </div>
              </div>
            )}
          </div>
        </div>
      )}

      {tab === "budget" && (
        <div className="planner-grid">
          <form className="card form-card" onSubmit={onEstimate}>
            <h3>Estimate your budget</h3>
            <p className="muted small">Configurable estimate (not a booking quote). Defaults apply where you leave a field blank.</p>
            <div className="form-row">
              <label>Travelers<input type="number" min={1} value={bTravelers} onChange={(e) => setBTravelers(Number(e.target.value))} /></label>
              <label>Days<input type="number" min={1} value={bDays} onChange={(e) => setBDays(Number(e.target.value))} /></label>
            </div>
            <div className="form-row">
              <label>Nights<input type="number" min={0} value={bNights} onChange={(e) => setBNights(Number(e.target.value))} /></label>
              <label>Currency<input value={bCurrency} onChange={(e) => setBCurrency(e.target.value)} /></label>
            </div>
            <label>Accommodation / night<input type="number" min={0} value={bAcc} onChange={(e) => setBAcc(e.target.value === "" ? "" : Number(e.target.value))} /></label>
            <label>Transport total<input type="number" min={0} value={bTransport} onChange={(e) => setBTransport(e.target.value === "" ? "" : Number(e.target.value))} /></label>
            <label>Food / person / day<input type="number" min={0} value={bFood} onChange={(e) => setBFood(e.target.value === "" ? "" : Number(e.target.value))} /></label>
            <label>Activities total<input type="number" min={0} value={bAct} onChange={(e) => setBAct(e.target.value === "" ? "" : Number(e.target.value))} /></label>
            <div className="form-row">
              <label>Entrance fees<input type="number" min={0} value={bFees} onChange={(e) => setBFees(e.target.value === "" ? "" : Number(e.target.value))} /></label>
              <label>Extras<input type="number" min={0} value={bExtras} onChange={(e) => setBExtras(e.target.value === "" ? "" : Number(e.target.value))} /></label>
            </div>
            {bError && <p className="error-text">{bError}</p>}
            <button className="btn btn-primary" type="submit" disabled={bLoading}>{bLoading ? "Calculating..." : "Calculate estimate"}</button>
          </form>

          <div className="card">
            <h3>Breakdown</h3>
            {!bResult && <p className="muted">Your category-wise estimate will appear here.</p>}
            {bResult && (
              <div className="stack">
                <div className="budget-total">
                  <div><p className="muted small">Estimated total</p><p className="budget-figure">{currency(bResult.total, bResult.currency)}</p></div>
                  <div><p className="muted small">Per person</p><p className="budget-figure sm">{currency(bResult.perPerson, bResult.currency)}</p></div>
                </div>
                <div className="breakdown">
                  {bResult.breakdown.map((line) => (
                    <div className="breakdown-row" key={line.category}>
                      <div><span className="breakdown-name">{line.category}</span><p className="muted small">{line.note}</p></div>
                      <strong>{currency(line.amount, bResult.currency)}</strong>
                    </div>
                  ))}
                </div>
                <p className="muted small">{bResult.note}</p>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

