import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ErrorBox } from "../components/ui";
import { useAuth } from "../context/AuthContext";

const ROLES = [
  { value: "VISITOR", label: "Visitor — explore and book" },
  { value: "GUIDE", label: "Guide — offer guided tours" },
  { value: "BUSINESS_OWNER", label: "Business owner — list your business" },
];

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [phone, setPhone] = useState("");
  const [requestedRole, setRequestedRole] = useState("VISITOR");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await register({
        email,
        password,
        fullName,
        phone: phone || undefined,
        requestedRole,
      });
      navigate("/", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Registration failed");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="page narrow">
      <div className="card form">
        <h1>Create your account</h1>
        <p className="muted">Join TourSphere to explore, plan and manage tourism.</p>
        {error ? <ErrorBox message={error} /> : null}
        <form onSubmit={submit}>
          <label className="field">
            <span className="field-label">Full name</span>
            <input
              className="input"
              required
              maxLength={160}
              value={fullName}
              onChange={(event) => setFullName(event.target.value)}
            />
          </label>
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
              minLength={8}
              maxLength={100}
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
            <span className="field-hint">At least 8 characters.</span>
          </label>
          <label className="field">
            <span className="field-label">Phone (optional)</span>
            <input
              className="input"
              maxLength={40}
              value={phone}
              onChange={(event) => setPhone(event.target.value)}
            />
          </label>
          <label className="field">
            <span className="field-label">I am a…</span>
            <select className="input" value={requestedRole} onChange={(event) => setRequestedRole(event.target.value)}>
              {ROLES.map((role) => (
                <option key={role.value} value={role.value}>
                  {role.label}
                </option>
              ))}
            </select>
          </label>
          <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
            {busy ? "Creating account…" : "Create account"}
          </button>
        </form>
        <p className="muted">
          Already have an account?{" "}
          <Link to="/login" className="link">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
