import { useCallback } from "react";
import { Link, useSearchParams } from "react-router-dom";
import BookingLayout from "./BookingLayout.jsx";
import { actions, receipt } from "../services/bookingFlow.js";

export default function BookingConfirmation() {
  const [params] = useSearchParams();
  const kind = params.get("type");
  const id = params.get("id");
  const load = useCallback(() => receipt(kind,id), [kind,id]);
  return <BookingLayout title="Reservation details" load={load}>{b =>
    <section className="dash-card confirm-card">
      <span className="dash-badge dash-badge-purple">{actions[b.kind].label}</span>
      <h2 className="dash-title confirm-title">{b.title}</h2>
      <dl className="dash-details confirm-details">
        {[[b.kind === "scrim" ? "Booking ID" : "Registration ID",b.id],
          ["Status",b.status],["Team",b.team],["Event ID",b.eventId],
          ["Date",b.event?.date],["Time",b.event?.time],["Listed fee",b.event?.fee]]
          .map(([label,value]) => <div className="dash-detail" key={label}><dt>{label}</dt><dd>{value ?? "—"}</dd></div>)}
      </dl>
      <Link className="dash-btn" to="/my-bookings">View my bookings</Link>
    </section>
  }</BookingLayout>;
}
