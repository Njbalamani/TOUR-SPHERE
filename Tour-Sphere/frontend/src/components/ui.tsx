import type { ReactNode } from "react";

export function Spinner({ label }: { label?: string }) {
  return (
    <div className="spinner-wrap" role="status">
      <span className="spinner" aria-hidden="true" />
      {label ? <span>{label}</span> : null}
    </div>
  );
}

export function ErrorBox({ message, details }: { message: string; details?: string[] }) {
  return (
    <div className="error-box" role="alert">
      <strong>{message}</strong>
      {details && details.length > 0 ? (
        <ul>
          {details.map((detail) => (
            <li key={detail}>{detail}</li>
          ))}
        </ul>
      ) : null}
    </div>
  );
}

export function EmptyState({ title, children }: { title: string; children?: ReactNode }) {
  return (
    <div className="empty-state">
      <p className="empty-title">{title}</p>
      {children ? <div className="muted">{children}</div> : null}
    </div>
  );
}

type BadgeTone = "default" | "green" | "amber" | "red" | "blue" | "violet";

export function Badge({ children, tone = "default" }: { children: ReactNode; tone?: BadgeTone }) {
  return <span className={`badge badge-${tone}`}>{children}</span>;
}

export function statusTone(status: string): BadgeTone {
  switch (status) {
    case "VERIFIED":
    case "PUBLISHED":
    case "CONFIRMED":
    case "COMPLETED":
    case "ACCEPTED":
    case "CAPTURED":
      return "green";
    case "PENDING":
    case "PENDING_OFFLINE":
    case "NEW":
    case "REVIEWED":
    case "DRAFT":
      return "amber";
    case "REJECTED":
    case "CANCELLED":
    case "DECLINED":
    case "FAILED":
    case "CRITICAL":
      return "red";
    case "HIGH":
      return "amber";
    case "MODERATE":
      return "blue";
    default:
      return "default";
  }
}

export function StarRating({ value }: { value: number | null | undefined }) {
  const rating = value ?? 0;
  const rounded = Math.round(rating * 2) / 2;
  return (
    <span className="stars" aria-label={`${rating.toFixed(1)} out of 5`}>
      {[1, 2, 3, 4, 5].map((star) => (
        <span key={star} className={star <= rounded ? "star filled" : "star"}>
          ★
        </span>
      ))}
      <span className="muted">{rating > 0 ? rating.toFixed(1) : "New"}</span>
    </span>
  );
}

export function Stat({ label, value, hint }: { label: string; value: ReactNode; hint?: string }) {
  return (
    <div className="stat">
      <span className="stat-value">{value}</span>
      <span className="stat-label">{label}</span>
      {hint ? <span className="stat-hint">{hint}</span> : null}
    </div>
  );
}

export function Field({ label, hint, children }: { label: string; hint?: string; children: ReactNode }) {
  return (
    <label className="field">
      <span className="field-label">{label}</span>
      {children}
      {hint ? <span className="field-hint">{hint}</span> : null}
    </label>
  );
}

export function Pagination({
  page,
  totalPages,
  onChange,
}: {
  page: number;
  totalPages: number;
  onChange: (page: number) => void;
}) {
  if (totalPages <= 1) {
    return null;
  }
  return (
    <div className="pagination">
      <button type="button" className="btn btn-ghost" disabled={page <= 0} onClick={() => onChange(page - 1)}>
        ← Prev
      </button>
      <span className="muted">
        Page {page + 1} of {totalPages}
      </span>
      <button
        type="button"
        className="btn btn-ghost"
        disabled={page + 1 >= totalPages}
        onClick={() => onChange(page + 1)}
      >
        Next →
      </button>
    </div>
  );
}

export function Alert({ tone = "info", children }: { tone?: "info" | "success" | "warning" | "error"; children: ReactNode }) {
  return <div className={`alert alert-${tone}`}>{children}</div>;
}
