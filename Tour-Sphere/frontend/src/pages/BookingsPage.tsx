import { useState } from "react";
import { Badge, EmptyState, ErrorBox, Spinner, statusTone } from "../components/ui";
import { useAuth } from "../context/AuthContext";
import { useApi } from "../hooks/useApi";
import { api } from "../lib/api";
import { currency, formatDate, formatDateTime, labelize } from "../lib/format";

export default function BookingsPage() {
  const { hasRole } = useAuth();
  const reservations = useApi(() => api.myReservations(), []);
  const requests = useApi(() => api.myBookingRequests(), []);
  const isOwner = hasRole("BUSINESS_OWNER", "ADMIN");
  const myBusinesses = useApi(() => (isOwner ? api.myBusinesses() : Promise.resolve([])), [isOwner]);

  const [error, setError] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<number | null>(null);
  const [selectedBusiness, setSelectedBusiness] = useState<number | "">("");
  const incoming = useApi(
    () => (selectedBusiness === "" ? Promise.resolve([]) : api.bookingRequestsForBusiness(Number(selectedBusiness))),
    [selectedBusiness],
  );

  const cancel = async (id: number) => {
    setBusyId(id);
    setError(null);
    try {
      await api.cancelReservation(id);
      reservations.reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not cancel reservation");
    } finally {
      setBusyId(null);
    }
  };

  const confirm = async (id: number) => {
    setBusyId(id);
    setError(null);
    try {
      await api.confirmReservation(id);
      reservations.reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not confirm reservation");
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="page">
      <div className="page-head">
        <div>
          <h1>Bookings</h1>
          <p className="muted">Your reservations and booking requests in one place.</p>
        </div>
      </div>

      {error ? <ErrorBox message={error} /> : null}

      <section className="section">
        <div className="section-head">
          <h2>My reservations</h2>
        </div>
        {reservations.loading ? <Spinner /> : null}
        {reservations.error ? <ErrorBox message={reservations.error} /> : null}
        {reservations.data && reservations.data.length === 0 ? <EmptyState title="No reservations yet" /> : null}
        <div className="stack">
          {reservations.data?.map((reservation) => (
            <div key={reservation.id} className="card pad">
              <div className="row-gap between">
                <h3>
                  {reservation.businessName ||
                    reservation.eventName ||
                    reservation.activityName ||
                    reservation.guideName ||
                    labelize(reservation.type)}
                </h3>
                <div className="row-gap">
                  <Badge tone={statusTone(reservation.status)}>{labelize(reservation.status)}</Badge>
                  <Badge tone={statusTone(reservation.paymentStatus)}>{labelize(reservation.paymentStatus)}</Badge>
                </div>
              </div>
              <div className="card-meta">
                <span>#{reservation.confirmationCode}</span>
                <span>👥 {reservation.guests} guests</span>
                <span>📅 {formatDate(reservation.startDate)}</span>
                {reservation.totalAmount ? <span>💶 {currency(reservation.totalAmount, reservation.currency)}</span> : null}
              </div>
              {reservation.notes ? <p className="muted">{reservation.notes}</p> : null}
              {reservation.status === "PENDING" ? (
                <div className="row-gap">
                  <button type="button" className="btn btn-primary btn-sm" disabled={busyId === reservation.id} onClick={() => confirm(reservation.id)}>
                    Confirm
                  </button>
                  <button type="button" className="btn btn-danger btn-sm" disabled={busyId === reservation.id} onClick={() => cancel(reservation.id)}>
                    Cancel
                  </button>
                </div>
              ) : null}
              {reservation.status === "CONFIRMED" ? (
                <button type="button" className="btn btn-danger btn-sm" disabled={busyId === reservation.id} onClick={() => cancel(reservation.id)}>
                  Cancel reservation
                </button>
              ) : null}
            </div>
          ))}
        </div>
      </section>

      <section className="section">
        <div className="section-head">
          <h2>My booking requests</h2>
        </div>
        {requests.loading ? <Spinner /> : null}
        {requests.error ? <ErrorBox message={requests.error} /> : null}
        {requests.data && requests.data.length === 0 ? <EmptyState title="No booking requests yet" /> : null}
        <div className="stack">
          {requests.data?.map((request) => (
            <div key={request.id} className="card pad">
              <div className="row-gap between">
                <h3>{request.businessName || "Business"}</h3>
                <Badge tone={statusTone(request.status)}>{labelize(request.status)}</Badge>
              </div>
              <p className="muted">{request.message}</p>
              <div className="card-meta">
                <span>📅 {formatDate(request.desiredDate)}</span>
                {request.partySize ? <span>👥 {request.partySize}</span> : null}
                <span>🕒 {formatDateTime(request.createdAt)}</span>
              </div>
              {request.responseMessage ? <p className="muted">Response: {request.responseMessage}</p> : null}
            </div>
          ))}
        </div>
      </section>

      {isOwner ? (
        <section className="section">
          <div className="section-head">
            <h2>Incoming requests</h2>
            <select
              className="input"
              value={selectedBusiness}
              onChange={(event) => setSelectedBusiness(event.target.value === "" ? "" : Number(event.target.value))}
            >
              <option value="">Select a business…</option>
              {myBusinesses.data?.map((business) => (
                <option key={business.id} value={business.id}>
                  {business.name}
                </option>
              ))}
            </select>
          </div>
          {selectedBusiness === "" ? <p className="muted">Select one of your businesses to view incoming requests.</p> : null}
          {incoming.loading ? <Spinner /> : null}
          {incoming.error ? <ErrorBox message={incoming.error} /> : null}
          {incoming.data && incoming.data.length === 0 ? <EmptyState title="No incoming requests" /> : null}
          <div className="stack">
            {incoming.data?.map((request) => (
              <div key={request.id} className="card pad">
                <div className="row-gap between">
                  <h3>Request #{request.id}</h3>
                  <Badge tone={statusTone(request.status)}>{labelize(request.status)}</Badge>
                </div>
                <p className="muted">{request.message}</p>
                <div className="row-gap">
                  <button
                    type="button"
                    className="btn btn-primary btn-sm"
                    onClick={() =>
                      api.respondBookingRequest(request.id, "ACCEPTED", "We look forward to hosting you!").then(() => incoming.reload())
                    }
                  >
                    Accept
                  </button>
                  <button
                    type="button"
                    className="btn btn-danger btn-sm"
                    onClick={() =>
                      api.respondBookingRequest(request.id, "DECLINED", "Sorry, we cannot accommodate this request.").then(() => incoming.reload())
                    }
                  >
                    Decline
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>
      ) : null}
    </div>
  );
}
