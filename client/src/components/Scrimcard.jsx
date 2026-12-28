import React from "react";
import { useNavigate } from "react-router-dom";

import {
    ArrowUpRight,
    CalendarDays,
    Clock3,
    MapPin,
    Trophy,
    Users,
} from "lucide-react";

export default function ScrimCard({ scrim }) {

    const navigate = useNavigate();

    // Get slot information from backend

    const slots = Number(scrim.slots ?? 0);

    const filled = Number(scrim.filled ?? 0);

    const available = Math.max(
        0,
        Number(scrim.available ?? (slots - filled)) || 0
    );

    // Calculate slot occupancy percentage

    const progress =
        slots > 0
            ? Math.max(0, Math.min(100, (filled / slots) * 100))
            : 0;

    // Entry fee and prize pool

    const fee = Number(scrim.fee ?? 0);

    const prize = Number(scrim.prize ?? 0);

    // Format scrim date

    const parsedDate = new Date(
        `${scrim.date}T00:00:00`
    );

    const date = Number.isNaN(parsedDate.getTime())
        ? "Not scheduled"
        : parsedDate.toLocaleDateString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric",
        });

    // Handle maps

    const maps =
        Array.isArray(scrim.maps) && scrim.maps.length > 0
            ? scrim.maps.join(" / ")
            : scrim.map || "Not specified";

    // Navigate to team registration

    const handleBooking = () => {

        if (available <= 0) return;

        navigate("/team-registration", {
            state: {
                event: {
                    id: scrim.id,
                    title: scrim.title,
                    type: "Scrim",
                    date: scrim.date,
                    time: scrim.time,
                    fee: `₹${fee}`,
                    left: available,
                },
            },
        });
    };

    return (

        <article className="scrim-card">

            {/* Card header */}

            <div className="card-topline">

                <span className="game-chip">
                    BGMI / {scrim.mode}
                </span>

                <span
                    className={`status-pill ${available > 0
                        ? "status-open"
                        : "status-full"
                        }`}
                >
                    <i />

                    {available > 0
                        ? "Slots open"
                        : "Full"}
                </span>

            </div>

            {/* Scrim information */}

            <div>

                <p className="organizer-name">
                    {scrim.organizer}
                </p>

                <h3>{scrim.title}</h3>

                <p className="map-line">

                    <MapPin size={14} />

                    {maps}

                    <span>•</span>

                    {scrim.perspective || "TPP"}

                </p>

            </div>

            {/* Entry fee and prize pool */}

            <div className="scrim-metrics">

                <div className="metric">

                    <span>ENTRY FEE</span>

                    <strong>
                        {fee === 0
                            ? "FREE"
                            : `₹${fee}`}
                    </strong>

                </div>

                <div className="metric">

                    <span>PRIZE POOL</span>

                    <strong className="green-value">
                        ₹{prize.toLocaleString("en-IN")}
                    </strong>

                </div>

            </div>

            {/* Date and time */}

            <div className="scrim-meta">

                <span>

                    <CalendarDays size={15} />

                    {date}

                </span>

                <span>

                    <Clock3 size={15} />

                    {scrim.time || "Not scheduled"}

                </span>

            </div>

            {/* Slot availability and progress */}

            <div className="slots-area">

                <div className="slots-label">

                    <span>

                        <Users size={14} />

                        Slots filled

                    </span>

                    <strong>
                        {filled}
                        <small> / {slots}</small>
                    </strong>

                </div>

                <div className="progress-track">

                    <div
                        className="progress-bar"
                        style={{
                            width: `${progress}%`
                        }}
                    />

                </div>

                <p>
                    {available} slots remaining
                </p>

            </div>

            {/* Booking button */}

            <button
                className="btn btn-primary card-action"
                disabled={available <= 0}
                onClick={handleBooking}
            >

                {available > 0
                    ? "Book now"
                    : "Slots full"}

                {available > 0 && (
                    <ArrowUpRight size={16} />
                )}

            </button>

            {/* Card footer */}

            <div className="card-footnote">

                <Trophy size={13} />

                Database event · Demo booking

            </div>

        </article>

    );
}