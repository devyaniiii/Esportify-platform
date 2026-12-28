import React from "react";
import {
    ArrowUpRight,
    CalendarDays,
    MapPin,
    Trophy,
    Users,
} from "lucide-react";
import { Link } from "react-router-dom";

export default function TournamentCard({ tournament: t }) {

    const available = Math.max(
        0,
        Number(t.available ?? (t.slots - t.filled)) || 0
    );

    const format = t.format || t.mode || "Squad";

    const map = t.map || t.maps?.join(" / ") || "Not specified";

    const status = t.status || "Unknown";

    const canBook =
        available > 0 &&
        status.toLowerCase() === "upcoming";

    const parsedDate = new Date(`${t.startDate}T00:00:00`);

    const date = Number.isNaN(parsedDate.getTime())
        ? "Not scheduled"
        : parsedDate.toLocaleDateString("en-IN", {
            day: "2-digit",
            month: "short",
        });

    return (
        <article className="tournament-card">

            <div className="tournament-art">
                <div className="art-grid" />

                <span className="tournament-kicker">
                    ESPORTIFY ORIGINAL
                </span>

                <Trophy
                    className="tournament-trophy"
                    size={58}
                />

                <span className="art-game">
                    {t.game || "BGMI"}
                </span>

                <span className="art-index">
                    {String(t.id).toUpperCase()}
                </span>
            </div>

            <div className="tournament-card-body">

                <div className="card-topline">
                    <span className="game-chip">
                        {format}
                    </span>

                    <span className={
                        canBook
                            ? "status-pill status-open"
                            : "status-pill"
                    }>
                        <i />
                        {status}
                    </span>
                </div>

                <p className="organizer-name">
                    {t.organizer}
                </p>

                <h3>{t.title}</h3>

                <p className="tournament-description">
                    {t.description}
                </p>

                <div className="tournament-mini-meta">

                    <span>
                        <CalendarDays size={14} />
                        {date}
                    </span>

                    <span>
                        <MapPin size={14} />
                        {map}
                    </span>

                    <span>
                        <Users size={14} />
                        {available} slots
                    </span>

                </div>

                <div className="tournament-prize-row">

                    <div>
                        <span>PRIZE POOL</span>

                        <strong>
                            ₹{Number(t.prize ?? 0)
                                .toLocaleString("en-IN")}
                        </strong>
                    </div>

                    <div>
                        <span>ENTRY</span>

                        <strong>
                            {Number(t.entryFee ?? 0) > 0
                                ? `₹${t.entryFee}`
                                : "FREE"}
                        </strong>
                    </div>

                </div>

                <div className="tournament-actions">

                    <Link
                        className="btn btn-secondary"
                        to={`/tournaments/${t.id}`}
                    >
                        View details
                        <ArrowUpRight size={15} />
                    </Link>

                    {canBook ? (
                        <Link
                            className="btn btn-primary"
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
                            className="btn btn-primary"
                            disabled
                        >
                            {available === 0
                                ? "Slots full"
                                : "Registration closed"}
                        </button>
                    )}

                </div>
            </div>
        </article>
    );
}