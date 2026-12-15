import React, { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";

import {
  ArrowLeft,
  CalendarDays,
  CheckCircle2,
  Clock3,
  MapPin,
  ShieldCheck,
  Trophy,
  Users,
} from "lucide-react";

import {
  getTournamentById
} from "../services/tournamentService.js";

export default function TournamentDetails() {

  const { id } = useParams();

  const [t, setTournament] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  // Fetch tournament from Spring Boot backend

  useEffect(() => {

    let active = true;

    setLoading(true);
    setError("");
    setTournament(null);

    getTournamentById(id)
      .then((response) => {
        if (active) {
          setTournament(response.data);
        }
      })
      .catch((err) => {

        console.error(err);

        if (active) {
          setError(
            err.response?.status === 404
              ? "Tournament not found"
              : "Failed to load tournament details"
          );
        }

      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };

  }, [id]);

  // Loading message

  if (loading) {
    return (
      <main className="content-wrap not-found">

        <Trophy size={40} />

        <h2>Loading tournament details...</h2>

        <p>Please wait.</p>

      </main>
    );
  }

  // Error handling

  if (error || !t) {
    return (
      <main className="content-wrap not-found">

        <span className="eyebrow">
          EVENT UNAVAILABLE
        </span>

        <h1>
          {error || "Tournament not found"}
        </h1>

        <Link
          className="btn btn-primary"
          to="/tournaments"
        >
          Browse tournaments
        </Link>

      </main>
    );
  }

  // Calculate available slots

  const available = Math.max(
    0,
    Number(t.available ?? (t.slots - t.filled)) || 0
  );

  // Handle frontend and backend field differences

  const format = t.format || t.mode || "Squad";

  const maps = Array.isArray(t.maps) && t.maps.length
    ? t.maps
    : [t.map || "Not specified"];

  const rules = Array.isArray(t.rules)
    ? t.rules
    : [];

  const status = t.status || "Unknown";

  const canBook =
    available > 0 &&
    status.toLowerCase() === "upcoming";

  // Format tournament date

  const parsedDate = new Date(
    `${t.startDate}T00:00:00`
  );

  const date = Number.isNaN(parsedDate.getTime())
    ? "Not scheduled"
    : parsedDate.toLocaleDateString("en-IN", {
      day: "numeric",
      month: "long",
      year: "numeric",
    });

  return (

    <main className="content-wrap details-page">

      {/* Back navigation */}

      <Link to="/tournaments" className="back-link">
        <ArrowLeft size={16} />
        Back to tournaments
      </Link>

      {/* Tournament hero section */}

      <section className="details-hero">

        <div className="details-art">
          <Trophy size={76} />
          <span>ESPORTIFY ORIGINAL</span>
        </div>

        <div className="details-copy">

          <span className="eyebrow">
            <i className="live-dot" />
            {status}
          </span>

          <p className="organizer-name">
            {t.organizer} · {t.game || "BGMI"}
          </p>

          <h1>{t.title}</h1>

          <p>{t.description}</p>

          <div className="details-tags">

            <span>{format}</span>

            <span>{maps.join(" / ")}</span>

            <span>
              {available} slots available
            </span>

          </div>

        </div>

      </section>

      {/* Tournament details layout */}

      <div className="details-layout">

        <div className="details-main">

          {/* Event overview */}

          <section className="detail-panel">

            <span className="section-eyebrow">
              EVENT OVERVIEW
            </span>

            <h2>Tournament details</h2>

            <p>{t.description}</p>

            <div className="overview-grid">

              <div>
                <CalendarDays />
                <span>DATE</span>
                <strong>{date}</strong>
              </div>

              <div>
                <Clock3 />
                <span>START TIME</span>
                <strong>{t.time}</strong>
              </div>

              <div>
                <MapPin />
                <span>MAP</span>
                <strong>
                  {maps.join(", ")}
                </strong>
              </div>

              <div>
                <Users />
                <span>FORMAT</span>
                <strong>{format}</strong>
              </div>

            </div>

          </section>

          {/* Tournament rules */}

          <section className="detail-panel">

            <span className="section-eyebrow">
              PLAY FAIR
            </span>

            <h2>Rules &amp; guidelines</h2>

            {rules.length > 0 ? (

              <ul className="rules-list">

                {rules.map((rule, i) => (

                  <li key={i}>
                    <CheckCircle2 size={17} />
                    <span>{rule}</span>
                  </li>

                ))}

              </ul>

            ) : (

              <p>No rules provided.</p>

            )}

          </section>

        </div>

        {/* Booking panel */}

        <aside
          className="booking-panel"
          id="register"
        >

          <span className="section-eyebrow">
            YOUR NEXT CHALLENGE
          </span>

          <h2>Event entry</h2>

          <div className="booking-prize">

            <span>PRIZE POOL</span>

            <strong>
              ₹{Number(t.prize ?? 0)
                .toLocaleString("en-IN")}
            </strong>

          </div>

          <div className="booking-row">

            <span>Entry fee</span>

            <strong>
              {Number(t.entryFee ?? 0) > 0
                ? `₹${t.entryFee}`
                : "FREE"}
            </strong>

          </div>

          <div className="booking-row">

            <span>Team slots</span>

            <strong>
              {available} / {t.slots} open
            </strong>

          </div>

          <div className="booking-row">

            <span>Booked slots</span>

            <strong>{t.filled ?? 0}</strong>

          </div>

          <div className="booking-row">

            <span>Tournament status</span>

            <strong>{status}</strong>

          </div>

          <div className="booking-row">

            <span>Registration</span>

            <strong
              className={
                canBook ? "green-value" : ""
              }
            >
              {canBook ? "Open" : "Closed"}
            </strong>

          </div>

          {canBook ? (

            <Link
              className="btn btn-primary booking-button"
              to="/team-registration"
              state={{
                event: {
                  id: t.id,
                  title: t.title,
                  type: "Tournament",
                  date: t.startDate,
                  time: t.time,
                  fee: `₹${t.entryFee ?? 0}`,
                  left: available,
                },
              }}
            >
              Book now
            </Link>

          ) : (

            <button
              className="btn btn-primary booking-button"
              disabled
            >
              {available === 0
                ? "Slots full"
                : "Registration closed"}
            </button>

          )}

          <p className="booking-disclaimer">

            <ShieldCheck size={14} />

            Demo registration. No payment is collected.

          </p>

        </aside>

      </div>

    </main>

  );
}