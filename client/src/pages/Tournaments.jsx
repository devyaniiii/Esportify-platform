import React, { useEffect, useMemo, useState } from "react";
import { CalendarDays, Search, Trophy } from "lucide-react";

import { getAllTournaments } from "../services/tournamentService.js";
import TournamentCard from "../components/TournamentCard.jsx";

export default function Tournaments() {
    const [tournaments, setTournaments] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [reload, setReload] = useState(0);

    const [search, setSearch] = useState("");
    const [format, setFormat] = useState("All");
    const [sort, setSort] = useState("date");

    // Fetch real tournaments from Spring Boot.
    useEffect(() => {
        let active = true;
        setLoading(true);
        setError("");

        getAllTournaments()
            .then(({ data }) => {
                if (!Array.isArray(data)) {
                    throw new Error("Expected an array of tournaments");
                }

                const events = data.map((t) => ({
                    ...t,
                    format: t.format || [t.mode, t.perspective].filter(Boolean).join(" "),
                    map: t.map || (Array.isArray(t.maps) ? t.maps.join(", ") : ""),
                    entryFee: Number(t.entryFee ?? t.fee ?? 0),
                    prize: Number(t.prize ?? 0),
                }));

                if (active) setTournaments(events);
            })
            .catch((err) => {
                if (active) {
                    console.error("Failed to load tournaments:", err);
                    setTournaments([]);
                    setError("Unable to load tournaments. Check that the Spring Boot backend is running.");
                }
            })
            .finally(() => {
                if (active) setLoading(false);
            });

        return () => { active = false; };
    }, [reload]);

    const filtered = useMemo(() => {
        const q = search.toLowerCase().trim();

        return tournaments
            .filter((t) => {
                const matchesSearch = [t.title, t.organizer, t.map, t.format,
                ...(Array.isArray(t.maps) ? t.maps : [])]
                    .join(" ")
                    .toLowerCase()
                    .includes(q);

                const matchesFormat =
                    format === "All" || t.format.toLowerCase().startsWith(format.toLowerCase());

                return matchesSearch && matchesFormat;
            })
            .sort((a, b) => {
                if (sort === "prize") return b.prize - a.prize;
                if (sort === "fee") return a.entryFee - b.entryFee;

                return new Date(a.startDate) - new Date(b.startDate);
            });
    }, [tournaments, search, format, sort]);

    const topPrize = tournaments.reduce((max, t) => Math.max(max, t.prize), 0);
    const openRegistration = tournaments.some((t) =>
        String(t.status ?? "").toLowerCase() === "upcoming" &&
        Number(t.available ?? (Number(t.slots ?? 0) - Number(t.filled ?? 0))) > 0
    );

    return (
        <main>
            {/* Tournament hero section */}
            <section className="hero hero-tournaments">
                <div className="hero-inner">
                    <span className="eyebrow">
                        <Trophy size={14} />
                        THE TOURNAMENT CIRCUIT
                    </span>

                    <h1>
                        PLAY BIG. <span>WIN BIGGER.</span>
                    </h1>

                    <p>
                        Discover upcoming tournaments, explore the rules, and
                        find your next shot at the podium.
                    </p>

                    <div className="hero-stats">
                        <div>
                            <strong>{loading || error ? "—" : String(tournaments.length).padStart(2, "0")}</strong>
                            <span>Total tournaments</span>
                        </div>

                        <div>
                            <strong>{loading || error ? "—" : `₹${topPrize.toLocaleString("en-IN")}`}</strong>
                            <span>Top prize pool</span>
                        </div>

                        <div>
                            <strong>{loading || error ? "—" : openRegistration ? "OPEN" : "—"}</strong>
                            <span>Upcoming events with slots</span>
                        </div>
                    </div>
                </div>
            </section>

            {/* Tournament listing section */}
            <div className="content-wrap">
                <section className="section-block">
                    <div className="section-heading">
                        <div>
                            <span className="section-eyebrow">
                                TOURNAMENT COMPETITIONS
                            </span>

                            <h2>
                                Tournaments{" "}
                                <span className="heading-muted">
                                    / All events
                                </span>
                            </h2>

                            <p>
                                Explore competition details before opening a
                                tournament page.
                            </p>
                        </div>

                        <span className="sample-badge">
                            {loading ? "LOADING EVENTS" : error ? "API UNAVAILABLE" : "DATABASE EVENTS"}
                        </span>
                    </div>

                    {/* Search, format, and sorting filters */}
                    <div className="tournament-filters">
                        <label className="tournament-search">
                            <Search size={17} />

                            <input
                                value={search}
                                onChange={(e) => setSearch(e.target.value)}
                                placeholder="Search tournaments or organizers"
                            />
                        </label>

                        <label className="select-filter">
                            <span>Format</span>

                            <select
                                value={format}
                                onChange={(e) => setFormat(e.target.value)}
                            >
                                <option>All</option>
                                <option>Squad</option>
                                <option>Duo</option>
                                <option>Solo</option>
                            </select>
                        </label>

                        <label className="select-filter">
                            <span>Sort by</span>

                            <select
                                value={sort}
                                onChange={(e) => setSort(e.target.value)}
                            >
                                <option value="date">Upcoming date</option>
                                <option value="prize">Highest prize</option>
                                <option value="fee">Lowest entry fee</option>
                            </select>
                        </label>
                    </div>

                    {/* Search results information */}
                    <div className="results-line">
                        <span>
                            {loading ? "Loading tournaments..." : error ? "Tournaments unavailable" : (
                                <><strong>{filtered.length}</strong> tournaments found</>
                            )}
                        </span>

                        <span>
                            <CalendarDays size={14} />
                            Event dates
                        </span>
                    </div>

                    {/* Tournament cards */}
                    <div className="tournament-grid">
                        {loading ? (
                            <div className="empty-state" role="status">
                                <Trophy size={28} />
                                <h3>Loading tournaments...</h3>
                                <p>Fetching tournament details from the server.</p>
                            </div>
                        ) : error ? (
                            <div className="empty-state" role="alert">
                                <Trophy size={28} />
                                <h3>Unable to load tournaments</h3>
                                <p>{error}</p>
                                <button className="btn btn-secondary" onClick={() => setReload((n) => n + 1)}>
                                    Try again
                                </button>
                            </div>
                        ) : filtered.length > 0 ? (
                            filtered.map((t) => (
                                <TournamentCard
                                    key={t.id}
                                    tournament={t}
                                />
                            ))
                        ) : (
                            <div className="empty-state">
                                <Trophy size={28} />

                                <h3>No tournaments found</h3>

                                <p>
                                    Try another search or format.
                                </p>

                                <button
                                    className="btn btn-secondary"
                                    onClick={() => {
                                        setSearch("");
                                        setFormat("All");
                                        setSort("date");
                                    }}
                                >
                                    Clear filters
                                </button>
                            </div>
                        )}
                    </div>
                </section>
            </div>
        </main>
    );
}
