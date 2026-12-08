import { Badge, EmptyState, ErrorBox, Spinner } from "../components/ui";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { formatDateTime, labelize } from "../lib/format";

export default function NotificationsPage() {
  const notifications = useApi(() => api.notifications(), []);

  const markRead = async (id: number) => {
    await api.markRead(id);
    notifications.reload();
  };

  const markAll = async () => {
    await api.markAllRead();
    notifications.reload();
  };

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Notifications</h1>
          <p className="muted">Booking updates, capacity alerts and system messages.</p>
        </div>
        <button type="button" className="btn btn-ghost" onClick={markAll}>
          Mark all read
        </button>
      </div>

      {notifications.loading ? <Spinner label="Loading notifications…" /> : null}
      {notifications.error ? <ErrorBox message={notifications.error} /> : null}
      {notifications.data && notifications.data.length === 0 ? <EmptyState title="No notifications" /> : null}

      <div className="stack">
        {notifications.data?.map((notification) => (
          <div key={notification.id} className={notification.read ? "card pad" : "card pad unread"}>
            <div className="row-gap between">
              <h3>{notification.title}</h3>
              <div className="row-gap">
                <Badge tone={notification.type === "CAPACITY_ALERT" ? "red" : "blue"}>
                  {labelize(notification.type)}
                </Badge>
                {!notification.read ? (
                  <button type="button" className="btn btn-ghost btn-sm" onClick={() => markRead(notification.id)}>
                    Mark read
                  </button>
                ) : null}
              </div>
            </div>
            <p className="muted">{notification.message}</p>
            <span className="muted tiny">{formatDateTime(notification.createdAt)}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
