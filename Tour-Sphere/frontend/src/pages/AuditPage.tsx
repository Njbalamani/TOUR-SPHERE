import { useState } from "react";
import { EmptyState, ErrorBox, Pagination, Spinner } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { formatDateTime } from "../lib/format";

export default function AuditPage() {
  const [actor, setActor] = useState("");
  const [appliedActor, setAppliedActor] = useState("");
  const [page, setPage] = useState(0);
  const logs = useApi(() => api.auditLogs({ actor: appliedActor, page, size: 25 }), [appliedActor, page]);

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Audit log</h1>
          <p className="muted">Administrative activity across the platform.</p>
        </div>
      </div>

      <form
        className="toolbar"
        onSubmit={(event) => {
          event.preventDefault();
          setPage(0);
          setAppliedActor(actor.trim());
        }}
      >
        <input
          className="input grow"
          placeholder="Filter by actor email…"
          value={actor}
          onChange={(event) => setActor(event.target.value)}
        />
        <button type="submit" className="btn btn-primary">
          Filter
        </button>
      </form>

      {logs.loading ? <Spinner label="Loading audit logs…" /> : null}
      {logs.error ? <ErrorBox message={logs.error} /> : null}
      {logs.data && logs.data.content.length === 0 ? <EmptyState title="No audit entries" /> : null}

      {logs.data && logs.data.content.length > 0 ? (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>When</th>
                <th>Actor</th>
                <th>Action</th>
                <th>Request</th>
                <th>Status</th>
                <th>IP</th>
              </tr>
            </thead>
            <tbody>
              {logs.data.content.map((log) => (
                <tr key={log.id}>
                  <td>{formatDateTime(log.createdAt)}</td>
                  <td>{log.actorEmail || "anonymous"}</td>
                  <td>{log.action}</td>
                  <td>
                    {log.httpMethod} {log.path}
                  </td>
                  <td>{log.statusCode}</td>
                  <td>{log.ipAddress || "—"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : null}

      {logs.data ? <Pagination page={logs.data.page} totalPages={logs.data.totalPages} onChange={setPage} /> : null}
    </div>
  );
}
