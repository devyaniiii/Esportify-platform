import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import AuthShell from "../../components/AuthShell.jsx";
import LobbyList from "../../components/LobbyList.jsx";
import { authenticate } from "../../services/playerSession.js";

const initialForm = { username: "", fullName: "", email: "", password: "", confirmPassword: "" };

// 0 to 4 based on length, mixed case, numbers and symbols
const passwordScore = (pw) => {
  let score = 0;
  if (pw.length >= 8) score++;
  if (/[a-z]/.test(pw) && /[A-Z]/.test(pw)) score++;
  if (/\d/.test(pw)) score++;
  if (/[^A-Za-z0-9]/.test(pw)) score++;
  return score;
};
const strengthLabels = ["", "Weak", "Okay", "Good", "Strong"];

// Strict rule: 8+ characters with small letter, capital letter, number and symbol
const passwordError = (pw) => {
  if (!pw) return "Enter a password";
  if (pw.length < 8) return "Password must be at least 8 characters";
  if (!/[a-z]/.test(pw)) return "Add at least one small letter (a-z)";
  if (!/[A-Z]/.test(pw)) return "Add at least one capital letter (A-Z)";
  if (!/\d/.test(pw)) return "Add at least one number (0-9)";
  if (!/[^A-Za-z0-9]/.test(pw)) return "Add at least one symbol, like @ # $ !";
  return "";
};

function PlayerRegister() {
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState(initialForm);
  const [errors, setErrors] = useState({});
  const [showPw, setShowPw] = useState(false);
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, [name]: "" }));
  };

  const validate = () => {
    const newErrors = {};
    if (form.username.trim().length < 3 || form.username.trim().length > 50) newErrors.username = "Use 3 to 50 characters";
    if (!form.fullName.trim() || form.fullName.trim().length > 100) newErrors.fullName = "Enter your full name (up to 100 characters)";
    if (!/^\S+@\S+\.\S+$/.test(form.email)) newErrors.email = "Enter a valid email, like you@example.com";
    if (passwordError(form.password)) newErrors.password = passwordError(form.password);
    if (form.confirmPassword !== form.password) newErrors.confirmPassword = "Passwords do not match";
    return newErrors;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const newErrors = validate();
    setErrors(newErrors);
    if (Object.keys(newErrors).length > 0) return;

    setLoading(true);
    try {
      const email = form.email.trim().toLowerCase();
      await authenticate("register", { username: form.username.trim(), fullName: form.fullName.trim(), email, password: form.password });

      const { from, event } = location.state || {};
      const destination = /^\/(?![\/\\])/.test(from || "") ? from : "/player/dashboard";
      navigate(destination, { replace: true, state: event ? { event } : undefined });
    } catch (error) {
      const status = error.response?.status;
      setErrors({ email: status === 401 ? "Check your email and password." :
        status === 409 ? "Username or email already in use." :
        status === 400 ? "Check your account details." :
        "Could not complete sign-in. Check the API response and your player account." });
    } finally {
      setLoading(false);
    }
  };


  const score = passwordScore(form.password);

  const field = (id, label, type, placeholder, autoComplete) => {
    const isPassword = type === "password";
    return (
      <div className="auth-field">
        <label htmlFor={id}>{label}</label>
        <div className="auth-input-wrap">
          <input
            id={id} name={id} placeholder={placeholder} autoComplete={autoComplete}
            type={isPassword && showPw ? "text" : type}
            value={form[id]} onChange={handleChange} aria-invalid={!!errors[id]}
          />
          {id === "password" && (
            <button type="button" className="auth-toggle" onClick={() => setShowPw((s) => !s)}>
              {showPw ? "Hide" : "Show"}
            </button>
          )}
        </div>
        {errors[id] && <span className="auth-error">{errors[id]}</span>}
        {id === "password" && !errors[id] && (
          <span className="auth-hint">Use 8+ characters with a capital letter, small letter, number and symbol.</span>
        )}
        {id === "password" && form.password && (
          <div className={`auth-strength auth-strength-${score}`}>
            {[0, 1, 2, 3].map((i) => <i key={i} className={i < score ? "on" : ""} />)}
            <span className="auth-strength-label">{strengthLabels[score] || "Too short"}</span>
          </div>
        )}
      </div>
    );
  };

  return (
    <AuthShell
      tabs
      headline={["BUILD YOUR", "SQUAD", "AND JOIN IN."]}
      accent={1}
      text="Create a free account to book scrims, register your team for tournaments and track your bookings."
      hero={<LobbyList />}
      switchText="Running events?"
      switchLabel="Admin login"
      switchTo="/admin/login"
    >
      <span className="portal-badge">Player sign up</span>

      <form onSubmit={handleSubmit} noValidate>
        {field("username", "In-game name", "text", "Your BGMI name", "nickname")}
        {field("fullName", "Full name", "text", "Your full name", "name")}
        {field("email", "Email", "email", "you@example.com", "email")}
        {field("password", "Password", "password", "Example: Esport@2026", "new-password")}
        {field("confirmPassword", "Confirm password", "password", "Re-enter your password", "new-password")}

        <button type="submit" className="auth-button" disabled={loading}>
          {loading && <span className="auth-spinner" aria-hidden="true" />}
          {loading ? "Creating account..." : "Create player account"}
        </button>
      </form>

      <p className="auth-switch">
        Already have an account? <Link state={location.state} to="/player/login">Log in</Link>
      </p>
    </AuthShell>
  );
}

export default PlayerRegister;
