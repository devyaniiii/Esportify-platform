import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import AuthShell from "../../components/AuthShell.jsx";
import LobbyList from "../../components/LobbyList.jsx";
import { authenticate } from "../../services/playerSession.js";

function PlayerLogin() {
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: localStorage.getItem("esportify.rememberEmail") || "", password: "", remember: !!localStorage.getItem("esportify.rememberEmail") });
  const [errors, setErrors] = useState({});
  const [showPw, setShowPw] = useState(false);
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm((prev) => ({ ...prev, [name]: type === "checkbox" ? checked : value }));
    setErrors((prev) => ({ ...prev, [name]: "" }));
  };

  const validate = () => {
    const newErrors = {};
    if (!form.email.trim()) newErrors.email = "Enter your email";
    else if (!/^\S+@\S+\.\S+$/.test(form.email))
      newErrors.email = "Enter a valid email, like you@example.com";
    if (!form.password) newErrors.password = "Enter your password";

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
      await authenticate("login", {  email, password: form.password });
      if (form.remember) localStorage.setItem("esportify.rememberEmail", email);
      else localStorage.removeItem("esportify.rememberEmail");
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


  return (
    <AuthShell
      tabs
      headline={["YOUR NEXT", "BGMI SCRIM", "STARTS HERE."]}
      accent={1}
      text="Log in to manage your squad, join custom rooms and track your BGMI rank."
      hero={<LobbyList />}
      switchText="Running events?"
      switchLabel="Admin login"
      switchTo="/admin/login"
    >
      <span className="portal-badge">Player login</span>

      <form onSubmit={handleSubmit} noValidate>
        <div className="auth-field">
          <label htmlFor="email">Email</label>
          <input
            id="email" name="email" type="email" autoComplete="email"
            placeholder="you@example.com"
            value={form.email} onChange={handleChange}
            aria-invalid={!!errors.email}
          />
          {errors.email && <span className="auth-error">{errors.email}</span>}
        </div>

        <div className="auth-field">
          <label htmlFor="password">Password</label>
          <div className="auth-input-wrap">
            <input
              id="password" name="password" autoComplete="current-password"
              type={showPw ? "text" : "password"}
              placeholder="Enter your password"
              value={form.password} onChange={handleChange}
              aria-invalid={!!errors.password}
            />
            <button type="button" className="auth-toggle" onClick={() => setShowPw((s) => !s)}>
              {showPw ? "Hide" : "Show"}
            </button>
          </div>
          {errors.password && <span className="auth-error">{errors.password}</span>}
        </div>

        <div className="auth-row">
          <label className="auth-check">
            <input type="checkbox" name="remember" checked={form.remember} onChange={handleChange} />
            Remember email
          </label>
          <Link to="/forgot-password" className="auth-link-underline">Forgot password?</Link>
        </div>

        <button type="submit" className="auth-button" disabled={loading}>
          {loading && <span className="auth-spinner" aria-hidden="true" />}
          {loading ? "Logging in..." : "Log in as Player"}
        </button>
      </form>

      <p className="auth-switch">
        New BGMI player? <Link state={location.state} to="/player/register">Create an account</Link>
      </p>
    </AuthShell>
  );
}

export default PlayerLogin;
