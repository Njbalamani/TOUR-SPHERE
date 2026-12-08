import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { ErrorBox } from "../components/ui";
import { useAuth } from "../context/AuthContext";

const DEMO_ACCOUNTS = [
  { label: "Visitor", email: "visitor@toursphere.local", password: "Visitor@12345" },
  { label: "Business owner", email: "business@toursphere.local", password: "Business@12345" },
  { label: "Authority", email: "authority@toursphere.local", password: "Authority@12345" },
  { label: "Admin", email: "admin@toursphere.local", password: "Admin@12345" },
];

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = (location.state as { from?: string } | null)?.from || "/";

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await login(email, password);
      navigate(from, { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Login failed");
    } finally {
      setBusy(false);
    }
  };

  const useDemo = (demoEmail: string, demoPassword: string) => {
    setEmail(demoEmail);
    setPassword(demoPassword);
  };

  return (
    <div className="page narrow">
      <div className="card form">
        <h1>Welcome back</h1>
        <p className="muted">Sign in to plan trips, book experiences and manage destinations.</p>
        {error ? <ErrorBox message={error} /> : null}
        <form onSubmit={submit}>
          <label className="field">
            <span className="field-label">Email</span>
            <input
              type="email"
              className="input"
              required
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          </label>
          <label className="field">
            <span className="field-label">Password</span>
            <input
              type="password"
              className="input"
              required
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
          </label>
          <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
            {busy ? "Signing in…" : "Sign in"}
          </button>
        </form>
        <p className="muted">
          New here?{" "}
          <Link to="/register" className="link">
            Create an account
          </Link>
        </p>
      </div>

      <div className="card pad">
        <h3>Demo accounts</h3>
        <p className="muted tiny">Sample dataset credentials.</p>
        <div className="grid grid-2">
          {DEMO_ACCOUNTS.map((account) => (
            <button
              key={account.email}
              type="button"
              className="btn btn-ghost"
              onClick={() => useDemo(account.email, account.password)}
            >
              {account.label}
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}
