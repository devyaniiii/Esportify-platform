import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

import Navbar from "../components/Navbar";
import Footer from "../components/Footer";

import { getAllScrims } from "../services/scrimService.js";
import { getAllTournaments } from "../services/tournamentService.js";

import "../styles/home.css";

// Demo leaderboard data

const leaderboard = [
    { rank: 1, team: "[Team Alpha]", matches: 18, kills: 96, points: 214 },
    { rank: 2, team: "[Team Bravo]", matches: 18, kills: 88, points: 201 },
    { rank: 3, team: "[Team Charlie]", matches: 17, kills: 79, points: 187 },
];

const steps = [
    {
        num: "01",
        title: "Create your team",
        text: "Add players by invite or open applications."
    },
    {
        num: "02",
        title: "Join a scrim",
        text: "Pick a slot or send a request to the organizer."
    },
    {
        num: "03",
        title: "Get room details",
        text: "Room ID and password unlock before each match."
    },
    {
        num: "04",
        title: "Track results",
        text: "Points and ranks update after every match."
    },
];

const aboutPoints = [
    {
        title: "Built for BGMI players",
        text: "Scrims, custom rooms and tournaments for solo, duo and squad players."
    },
    {
        title: "Fair and transparent",
        text: "Points update after every match and organizers can set their own scoring."
    },
    {
        title: "Easy for organizers",
        text: "Create a scrim, approve slot requests and share room details on time."
    },
];

const filters = ["All", "Solo", "Duo", "Squad"];

// Calculate available slots

const getAvailable = (event) => {
    return Math.max(
        0,
        Number(
            event.available ??
            (Number(event.slots ?? 0) - Number(event.filled ?? 0))
        ) || 0
    );
};

// Format date

const formatDate = (value) => {
    if (!value) return "Not scheduled";

    const date = new Date(
        `${String(value).slice(0, 10)}T00:00:00`
    );

    if (Number.isNaN(date.getTime())) {
        return "Not scheduled";
    }

    return date.toLocaleDateString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
    });
};

// Format time

const formatTime = (value) => {
    if (!value) return "Not scheduled";

    const [hours, minutes] = String(value).split(":");

    const hour = Number(hours);

    if (!Number.isFinite(hour)) {
        return value;
    }

    const period = hour >= 12 ? "PM" : "AM";

    return `${hour % 12 || 12}:${minutes || "00"} ${period}`;
};

function Home() {

    // =========================
    // STATE
    // =========================

    const [scrims, setScrims] = useState([]);
    const [tournaments, setTournaments] = useState([]);

    const [scrimsLoading, setScrimsLoading] = useState(true);
    const [tournamentsLoading, setTournamentsLoading] = useState(true);

    const [scrimsError, setScrimsError] = useState("");
    const [tournamentsError, setTournamentsError] = useState("");

    const [filter, setFilter] = useState("All");

    const [form, setForm] = useState({
        name: "",
        email: "",
        message: ""
    });

    const [sent, setSent] = useState(false);

    // =========================
    // FETCH DATA FROM BACKEND
    // =========================

    useEffect(() => {

        let active = true;

        getAllScrims()
            .then((response) => {

                if (!Array.isArray(response.data)) {
                    throw new Error("Invalid scrim response");
                }

                if (active) {
                    setScrims(response.data);
                    setScrimsError("");
                }

            })
            .catch((error) => {

                console.error("Scrims error:", error);

                if (active) {
                    setScrimsError("Unable to load scrims.");
                }

            })
            .finally(() => {

                if (active) {
                    setScrimsLoading(false);
                }

            });

        getAllTournaments()
            .then((response) => {

                if (!Array.isArray(response.data)) {
                    throw new Error("Invalid tournament response");
                }

                if (active) {
                    setTournaments(response.data);
                    setTournamentsError("");
                }

            })
            .catch((error) => {

                console.error("Tournaments error:", error);

                if (active) {
                    setTournamentsError("Unable to load tournaments.");
                }

            })
            .finally(() => {

                if (active) {
                    setTournamentsLoading(false);
                }

            });

        return () => {
            active = false;
        };

    }, []);

    // =========================
    // UPCOMING SCRIMS
    // =========================

    const today = new Date();

    today.setHours(0, 0, 0, 0);

    const upcomingScrims = scrims
        .filter((s) => {

            const date = new Date(`${s.date}T00:00:00`);

            return date >= today;

        })
        .sort((a, b) =>

            `${a.date}T${a.time || "00:00"}`
                .localeCompare(`${b.date}T${b.time || "00:00"}`)

        );

    const visibleScrims = upcomingScrims
        .filter((s) =>

            filter === "All" ||
            String(s.mode).toLowerCase() === filter.toLowerCase()

        )
        .slice(0, 6);

    // =========================
    // FEATURED SCRIM
    // =========================

    const featuredScrim =
        upcomingScrims.find((s) => getAvailable(s) > 0)
        || upcomingScrims[0];

    const featuredSlots = Number(featuredScrim?.slots ?? 0);

    const featuredFilled = Number(featuredScrim?.filled ?? 0);

    const featuredProgress =
        featuredSlots > 0
            ? Math.max(
                0,
                Math.min(100, (featuredFilled / featuredSlots) * 100)
            )
            : 0;

    // =========================
    // FEATURED TOURNAMENTS
    // =========================

    const featuredTournaments = tournaments
        .filter((t) =>

            String(t.status).toLowerCase() === "upcoming" &&
            new Date(`${t.startDate}T00:00:00`) >= today

        )
        .sort((a, b) =>

            new Date(a.startDate) - new Date(b.startDate)

        )
        .slice(0, 3);

    // =========================
    // HOMEPAGE STATISTICS
    // =========================

    const totalAvailableSlots = upcomingScrims.reduce(
        (total, s) => total + getAvailable(s),
        0
    );

    // =========================
    // CONTACT FORM (DEMO)
    // =========================

    const handleChange = (e) => {

        setForm({
            ...form,
            [e.target.name]: e.target.value
        });

        setSent(false);
    };

    const handleSubmit = (e) => {

        e.preventDefault();

        setSent(true);

        setForm({
            name: "",
            email: "",
            message: ""
        });
    };

    return (

        <div className="home">

            <Navbar />

            {/* HERO */}

            <section className="hero">

                <div className="hero-left">

                    <span className="live-pill">
                        ● {scrimsLoading
                            ? "Loading scrims..."
                            : scrimsError
                                ? "Scrims unavailable"
                                : `${upcomingScrims.length} upcoming BGMI scrims`}
                    </span>

                    <h1>
                        PLAY SCRIMS. <br />
                        WIN TOURNAMENTS. <br />

                        <span className="orange">
                            CLIMB THE RANKS.
                        </span>
                    </h1>

                    <p className="hero-text">
                        Find BGMI custom rooms, register your squad of 4,
                        get the Room ID and password on time, and see
                        live standings after every match.
                    </p>

                    <div className="hero-buttons">

                        <Link
                            to="/scrims"
                            className="btn btn-orange big"
                        >
                            Book Scrims
                        </Link>

                        <Link
                            to="/team-registration"
                            className="btn btn-outline big"
                        >
                            Create your team
                        </Link>

                    </div>

                    {/* Dynamic statistics */}

                    <div className="stats">

                        <div>
                            <strong>
                                {scrimsLoading || scrimsError
                                    ? "—"
                                    : scrims.length}
                            </strong>

                            <span>Total scrims</span>
                        </div>

                        <div>
                            <strong>
                                {tournamentsLoading || tournamentsError
                                    ? "—"
                                    : tournaments.length}
                            </strong>

                            <span>Tournaments</span>
                        </div>

                        <div>
                            <strong>
                                {scrimsLoading || scrimsError
                                    ? "—"
                                    : totalAvailableSlots}
                            </strong>

                            <span>Available scrim slots</span>
                        </div>

                    </div>

                </div>

                {/* FEATURED SCRIM CARD */}

                <div className="hero-right">

                    <div className="featured-card">

                        <div className="scrim-top">

                            <span className="featured-tag">
                                FEATURED
                            </span>

                            {featuredScrim && (

                                <span className="scrim-time">
                                    {formatDate(featuredScrim.date)}
                                    {" · "}
                                    {formatTime(featuredScrim.time)}
                                </span>

                            )}

                        </div>

                        {scrimsLoading ? (

                            <h2>Loading featured scrim...</h2>

                        ) : scrimsError ? (

                            <h2>{scrimsError}</h2>

                        ) : featuredScrim ? (

                            <>

                                <h2>{featuredScrim.title}</h2>

                                <div className="tags">

                                    <span>{featuredScrim.mode}</span>

                                    <span>
                                        {featuredScrim.perspective || "TPP"}
                                    </span>

                                    <span>
                                        ₹{Number(featuredScrim.prize ?? 0)
                                            .toLocaleString("en-IN")} prize
                                    </span>

                                    <span>
                                        {featuredScrim.maps?.join(", ")
                                            || featuredScrim.map
                                            || "Not specified"}
                                    </span>

                                </div>

                                <div className="slots-row">

                                    <span>Slots filled</span>

                                    <span>
                                        {featuredFilled} / {featuredSlots}
                                    </span>

                                </div>

                                <div className="progress">

                                    <div
                                        className="progress-fill"
                                        style={{
                                            width: `${featuredProgress}%`
                                        }}
                                    />

                                </div>

                                <Link
                                    to="/scrims"
                                    className="btn btn-light full"
                                >
                                    {getAvailable(featuredScrim) > 0
                                        ? "Explore scrims"
                                        : "Browse other scrims"}
                                </Link>

                            </>

                        ) : (

                            <>

                                <h2>No upcoming scrims</h2>

                                <Link
                                    to="/scrims"
                                    className="btn btn-light full"
                                >
                                    Explore scrims
                                </Link>

                            </>

                        )}

                    </div>

                </div>

            </section>

            {/* UPCOMING SCRIMS */}

            <section className="section" id="scrims">

                <div className="section-head">

                    <h2 className="section-title">
                        UPCOMING BGMI SCRIMS
                    </h2>

                    <div className="filters">

                        {filters.map((f) => (

                            <button
                                key={f}
                                className={
                                    filter === f
                                        ? "chip active"
                                        : "chip"
                                }
                                onClick={() => setFilter(f)}
                            >
                                {f}
                            </button>

                        ))}

                    </div>

                </div>

                <div className="scrim-grid">

                    {scrimsLoading ? (

                        <p>Loading scrims...</p>

                    ) : scrimsError ? (

                        <p>{scrimsError}</p>

                    ) : visibleScrims.length === 0 ? (

                        <p>No upcoming scrims found.</p>

                    ) : (

                        visibleScrims.map((s) => (

                            <div
                                key={s.id}
                                className="scrim-card"
                            >

                                <div className="scrim-top">

                                    <span className="scrim-type">
                                        {String(s.mode).toUpperCase()}
                                        {" · "}
                                        {s.perspective || "TPP"}
                                    </span>

                                    <span className="scrim-time">
                                        {formatDate(s.date)}
                                        {" · "}
                                        {formatTime(s.time)}
                                    </span>

                                </div>

                                <h3 className="scrim-title">
                                    {s.title}
                                </h3>

                                <p className="scrim-info">
                                    {s.organizer}
                                </p>

                                <p className="scrim-info">
                                    {s.filled ?? 0} / {s.slots ?? 0} slots
                                </p>

                                <p className="scrim-info">
                                    Entry: {Number(s.fee ?? 0) === 0
                                        ? "FREE"
                                        : `₹${s.fee}`}
                                </p>

                                <p className="scrim-info">
                                    Prize: ₹{Number(s.prize ?? 0)
                                        .toLocaleString("en-IN")}
                                </p>

                                <p className="scrim-info">
                                    {getAvailable(s)} slots remaining
                                </p>

                                {getAvailable(s) > 0 ? (

                                    <Link
                                        to="/team-registration"
                                        className="btn btn-orange full"
                                        state={{
                                            event: {
                                                id: s.id,
                                                title: s.title,
                                                type: "Scrim",
                                                date: s.date,
                                                time: s.time,
                                                fee: `₹${s.fee ?? 0}`,
                                                left: getAvailable(s),
                                            },
                                        }}
                                    >
                                        Join now
                                    </Link>

                                ) : (

                                    <button
                                        className="btn btn-dark full"
                                        disabled
                                    >
                                        Slots full
                                    </button>

                                )}

                            </div>

                        ))

                    )}

                </div>

            </section>

            {/* FEATURED TOURNAMENTS */}

            <section className="section" id="tournaments">

                <h2 className="section-title">
                    FEATURED TOURNAMENTS
                </h2>

                <div className="tournament-grid">

                    {tournamentsLoading ? (

                        <p>Loading tournaments...</p>

                    ) : tournamentsError ? (

                        <p>{tournamentsError}</p>

                    ) : featuredTournaments.length === 0 ? (

                        <p>No upcoming tournaments found.</p>

                    ) : (

                        featuredTournaments.map((t) => (

                            <div
                                key={t.id}
                                className="scrim-card"
                            >

                                <div className="scrim-top">

                                    <span className="scrim-type">
                                        TOURNAMENT
                                    </span>

                                    <span className="scrim-time">
                                        {t.status}
                                    </span>

                                </div>

                                <h3 className="scrim-title">
                                    {t.title}
                                </h3>

                                <div className="prize">
                                    ₹{Number(t.prize ?? 0)
                                        .toLocaleString("en-IN")}
                                </div>

                                <div className="t-meta">

                                    <span>
                                        {formatDate(t.startDate)}
                                    </span>

                                    <span>
                                        {formatTime(t.time)}
                                    </span>

                                </div>

                                <p className="scrim-info">
                                    {t.format || t.mode || "Not specified"}
                                </p>

                                <p className="scrim-info">
                                    {getAvailable(t)} slots available
                                </p>

                                <Link
                                    to={`/tournaments/${t.id}`}
                                    className="btn btn-orange full"
                                >
                                    View details
                                </Link>

                            </div>

                        ))

                    )}

                </div>

            </section>

            {/* LEADERBOARD - DEMO */}

            <section className="section" id="leaderboard">

                <h2 className="section-title">
                    WEEKLY LEADERBOARD
                </h2>

                <p className="note">
                    Sample leaderboard data
                </p>

                <div className="table-box">

                    <table>

                        <thead>

                            <tr>
                                <th>#</th>
                                <th>Team</th>
                                <th>Matches</th>
                                <th>Kills</th>
                                <th>Points</th>
                            </tr>

                        </thead>

                        <tbody>

                            {leaderboard.map((row) => (

                                <tr key={row.rank}>

                                    <td className="orange rank">
                                        {row.rank}
                                    </td>

                                    <td className="bold">
                                        {row.team}
                                    </td>

                                    <td>{row.matches}</td>

                                    <td>{row.kills}</td>

                                    <td className="bold">
                                        {row.points}
                                    </td>

                                </tr>

                            ))}

                        </tbody>

                    </table>

                </div>

                <p className="note">
                    Example scoring (organizers can change it):
                    placement points 1st 10, 2nd 6, 3rd 5,
                    4th 4, 5th 3, 6th 2, 7th–8th 1,
                    plus 1 point per kill.
                </p>

            </section>

            {/* HOW IT WORKS */}

            <section className="how" id="how-it-works">

                <h2 className="section-title">
                    HOW IT WORKS
                </h2>

                <div className="steps">

                    {steps.map((s) => (

                        <div key={s.num} className="step">

                            <div className="step-num">
                                {s.num}
                            </div>

                            <h3>{s.title}</h3>

                            <p>{s.text}</p>

                        </div>

                    ))}

                </div>

            </section>

            {/* ABOUT US */}

            <section className="about" id="about">

                <div>

                    <h2 className="section-title">
                        ABOUT US
                    </h2>

                    <p>
                        Esportify is a community platform where BGMI
                        players find scrims, join tournaments and see
                        how their squad ranks. It started as a final
                        year project by a team of three students
                        who wanted an easier way to run and join
                        custom rooms.
                    </p>

                    <p>
                        Players get one place to manage their team
                        and registrations. Organizers get tools
                        to approve slots, share room details and
                        publish results.
                    </p>

                </div>

                <div className="about-points">

                    {aboutPoints.map((p) => (

                        <div
                            key={p.title}
                            className="about-point"
                        >

                            <h3>{p.title}</h3>

                            <p>{p.text}</p>

                        </div>

                    ))}

                </div>

            </section>

            {/* CONTACT - DEMO */}

            <section className="contact" id="contact">

                <div className="contact-grid">

                    <div className="contact-info">

                        <h2 className="section-title">
                            CONTACT US
                        </h2>

                        <p>
                            Have a question about a scrim,
                            tournament or your account?
                        </p>

                        <p>
                            Demo contact form.
                            Message delivery is not connected yet.
                        </p>

                        <p className="contact-line">
                            support@esportify.com
                        </p>

                    </div>

                    <form
                        className="contact-form"
                        onSubmit={handleSubmit}
                    >

                        <input
                            type="text"
                            name="name"
                            placeholder="Your name"
                            value={form.name}
                            onChange={handleChange}
                            required
                        />

                        <input
                            type="email"
                            name="email"
                            placeholder="you@example.com"
                            value={form.email}
                            onChange={handleChange}
                            required
                        />

                        <textarea
                            name="message"
                            placeholder="Your message"
                            rows="5"
                            value={form.message}
                            onChange={handleChange}
                            required
                        />

                        <button
                            type="submit"
                            className="btn btn-orange big"
                        >
                            Send message
                        </button>

                        {sent && (

                            <p className="form-success">
                                Demo form submitted.
                                No message was sent.
                            </p>

                        )}

                    </form>

                </div>

            </section>

            <Footer />

        </div>

    );
}

export default Home;